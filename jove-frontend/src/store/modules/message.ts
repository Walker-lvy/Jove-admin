import { defineStore } from "pinia";
import { store } from "@/store";
import { storageLocal } from "@pureadmin/utils";
import { getToken } from "@/utils/auth";
import { ElNotification } from "element-plus";
import {
  inboxListMessage,
  inboxUnreadCount,
  markInboxRead
} from "@/api/message";
import type { ReceiverDetailVo } from "@/api/system/types";

export interface MessagePushPayload {
  type?: string;
  messageId: number;
  receiverId: number;
  title: string;
  content: string;
  msgCategory?: string;
  link?: string;
  sendTime?: string;
  createTime?: string;
}

interface State {
  socket: WebSocket | null;
  online: boolean;
  connecting: boolean;
  wsBaseUrl: string;
  manualClose: boolean;
  reconnectAttempts: number;
  heartbeatTimer: number | null;
  reconnectTimer: number | null;
  lockTimer: number | null;
  lockEventsReady: boolean;
  missedPongs: number;
  unreadCount: number;
  latestUnread: MessagePushPayload[];
  inboxItems: ReceiverDetailVo[];
  hasNewMessage: boolean;
}

const OFFLINE_FLAG = "message-offline-pulled";
const WS_LOCK_KEY = "message-ws-owner";
const WS_LOCK_TTL = 15_000;
const WS_LOCK_RENEW_INTERVAL = 5_000;
const HEARTBEAT_INTERVAL = 25_000;
const MAX_MISSED_PONGS = 2;
const TAB_ID = `${Date.now()}-${Math.random().toString(36).slice(2)}`;
const WS_LOG_PREFIX = "[message-ws]";

export const useMessageStore = defineStore("message", {
  state: (): State => ({
    socket: null,
    online: false,
    connecting: false,
    wsBaseUrl: "",
    manualClose: false,
    reconnectAttempts: 0,
    heartbeatTimer: null,
    reconnectTimer: null,
    lockTimer: null,
    lockEventsReady: false,
    missedPongs: 0,
    unreadCount: 0,
    latestUnread: [],
    inboxItems: [],
    hasNewMessage: false
  }),
  actions: {
    setUnreadCount(count: number) {
      this.unreadCount = count;
    },
    setLatestUnread(items: MessagePushPayload[]) {
      this.latestUnread = items;
    },
    connect(wsBaseUrl: string) {
      this.wsBaseUrl = wsBaseUrl;
      this.setupWsLockEvents();
      if (
        this.connecting ||
        (this.socket && this.socket.readyState === WebSocket.OPEN)
      ) {
        this.debugLog("skip connect", {
          connecting: this.connecting,
          readyState: this.socket?.readyState
        });
        return;
      }
      const token = getToken()?.accessToken;
      if (!token) {
        this.debugLog("skip connect: missing token");
        return;
      }
      if (!this.acquireWsLock()) {
        this.debugLog("skip connect: another tab owns websocket lock");
        this.scheduleReconnect();
        return;
      }

      const url = `${wsBaseUrl}/ws/message-client?token=${encodeURIComponent(token)}`;
      this.debugLog("connecting", {
        url: `${wsBaseUrl}/ws/message-client?token=***`,
        tabId: TAB_ID
      });
      this.connecting = true;
      this.manualClose = false;
      const socket = new WebSocket(url);
      this.socket = socket;

      socket.onopen = () => {
        this.debugLog("opened", { tabId: TAB_ID });
        this.connecting = false;
        this.online = true;
        this.reconnectAttempts = 0;
        this.startHeartbeat();
        this.startLockRenewal();
        if (!storageLocal().getItem(OFFLINE_FLAG)) {
          this.offlinePull();
        }
      };
      socket.onmessage = ev => this.onMessage(ev);
      socket.onerror = event => {
        this.debugLog("error", event);
        this.connecting = false;
        this.online = false;
      };
      socket.onclose = event => {
        this.debugLog("closed", {
          code: event.code,
          reason: event.reason,
          wasClean: event.wasClean,
          manualClose: this.manualClose
        });
        this.stopHeartbeat();
        this.connecting = false;
        this.online = false;
        this.socket = null;
        if (!this.manualClose) {
          this.releaseWsLock();
          this.scheduleReconnect();
        }
      };
    },
    disconnect() {
      this.debugLog("disconnect");
      this.manualClose = true;
      this.stopHeartbeat();
      this.stopReconnectTimer();
      this.stopLockRenewal();
      this.releaseWsLock();
      this.socket?.close();
      this.socket = null;
      this.online = false;
      this.connecting = false;
    },
    sendAck(
      messageId: number,
      receiverId: number,
      status: "received" | "rejected" = "received"
    ) {
      if (!this.socket || this.socket.readyState !== WebSocket.OPEN) return;
      this.socket.send(
        JSON.stringify({
          type: "message.ack",
          messageId,
          receiverId,
          status,
          ts: Date.now()
        })
      );
    },
    onMessage(ev: MessageEvent) {
      let payload: MessagePushPayload;
      try {
        const raw = JSON.parse(ev.data);
        if (raw?.type === "pong") {
          this.debugLog("pong", { ts: raw.ts });
          this.missedPongs = 0;
          return;
        }
        payload = raw?.data || raw;
      } catch {
        return;
      }

      if (payload.type !== "message.push") return;

      this.sendAck(payload.messageId, payload.receiverId, "received");
      ElNotification({
        title: payload.title,
        message: payload.content,
        type: "info",
        duration: 4500,
        onClick: () => {
          if (payload.link) window.open(payload.link, "_blank");
        }
      });

      this.unreadCount += 1;
      this.latestUnread = [payload, ...this.latestUnread].slice(0, 20);
      this.prependInboxPayload(payload);
      this.hasNewMessage = true;
      window.setTimeout(() => {
        this.hasNewMessage = false;
      }, 1400);
    },
    prependInboxPayload(payload: MessagePushPayload) {
      if (!payload.receiverId) return;
      const item: ReceiverDetailVo = {
        id: payload.receiverId,
        messageId: payload.messageId,
        userId: 0,
        title: payload.title,
        content: payload.content,
        msgCategory: payload.msgCategory,
        link: payload.link,
        pushStatus: "SUCCESS",
        pushChannel: "websocket",
        pushTime: payload.sendTime || payload.createTime || "",
        isRead: 0,
        readTime: "",
        isRevoked: 0,
        revokeTime: ""
      };
      this.inboxItems = [
        item,
        ...this.inboxItems.filter(existing => existing.id !== item.id)
      ].slice(0, 20);
    },
    async refreshInbox(pageSize = 8) {
      try {
        const res = await inboxListMessage({
          pageNum: 1,
          pageSize,
          isOfflinePull: false
        });
        this.inboxItems = res?.list || [];
      } catch {
        // best effort
      }
    },
    async offlinePull() {
      try {
        const res = await inboxListMessage({
          pageNum: 1,
          pageSize: 3,
          isOfflinePull: true
        });
        const list = res?.list || [];
        if (list.length > 0) {
          this.inboxItems = [
            ...list,
            ...this.inboxItems.filter(
              item => !list.some(pulled => pulled.id === item.id)
            )
          ].slice(0, 20);
          this.latestUnread = [
            ...list.map(item => ({
              messageId: item.messageId,
              receiverId: item.id,
              title: item.title || `消息 #${item.messageId}`,
              content: item.content || "",
              msgCategory: item.msgCategory,
              link: item.link,
              sendTime: item.pushTime
            })),
            ...this.latestUnread
          ].slice(0, 20);
          await this.refreshUnreadCount();
        }
        storageLocal().setItem(OFFLINE_FLAG, true);
      } catch {
        // best effort
      }
    },
    async refreshUnreadCount() {
      try {
        this.unreadCount = await inboxUnreadCount();
      } catch {
        // best effort
      }
    },
    async markRead(receiverId: number) {
      const target = this.inboxItems.find(item => item.id === receiverId);
      const wasUnread = target?.isRead === 0;
      try {
        await markInboxRead(receiverId);
        if (target) target.isRead = 1;
        this.latestUnread = this.latestUnread.filter(
          item => item.receiverId !== receiverId
        );
        if (wasUnread) {
          this.unreadCount = Math.max(0, this.unreadCount - 1);
        }
      } catch {
        // best effort
      }
    },
    async bootstrap(wsBaseUrl?: string) {
      if (wsBaseUrl) this.connect(wsBaseUrl);
      await Promise.all([this.refreshUnreadCount(), this.refreshInbox()]);
      if (!storageLocal().getItem(OFFLINE_FLAG)) {
        await this.offlinePull();
      }
    },
    clearNewMessagePulse() {
      this.hasNewMessage = false;
    },
    startHeartbeat() {
      this.stopHeartbeat();
      this.missedPongs = 0;
      this.debugLog("heartbeat start", { interval: HEARTBEAT_INTERVAL });
      this.heartbeatTimer = window.setInterval(() => {
        if (!this.socket || this.socket.readyState !== WebSocket.OPEN) return;
        this.missedPongs += 1;
        if (this.missedPongs > MAX_MISSED_PONGS) {
          this.debugLog("heartbeat timeout, closing socket", {
            missedPongs: this.missedPongs
          });
          this.socket.close();
          return;
        }
        this.debugLog("ping", { missedPongs: this.missedPongs });
        this.socket.send(JSON.stringify({ type: "ping", ts: Date.now() }));
      }, HEARTBEAT_INTERVAL);
    },
    stopHeartbeat() {
      if (this.heartbeatTimer) {
        window.clearInterval(this.heartbeatTimer);
        this.heartbeatTimer = null;
      }
      this.missedPongs = 0;
    },
    scheduleReconnect() {
      if (!this.wsBaseUrl || this.reconnectTimer) return;
      const delay = Math.min(10_000, 1000 * 2 ** this.reconnectAttempts);
      this.debugLog("schedule reconnect", {
        delay,
        attempt: this.reconnectAttempts + 1
      });
      this.reconnectAttempts += 1;
      this.reconnectTimer = window.setTimeout(() => {
        this.reconnectTimer = null;
        this.connect(this.wsBaseUrl);
      }, delay);
    },
    stopReconnectTimer() {
      if (this.reconnectTimer) {
        window.clearTimeout(this.reconnectTimer);
        this.reconnectTimer = null;
      }
    },
    acquireWsLock() {
      const now = Date.now();
      const raw = window.localStorage.getItem(WS_LOCK_KEY);
      if (raw) {
        try {
          const current = JSON.parse(raw) as { tabId: string; expiresAt: number };
          if (current.tabId !== TAB_ID && current.expiresAt > now) {
            return false;
          }
        } catch {
          // ignore invalid lock
        }
      }
      this.writeWsLock();
      this.debugLog("lock acquired", { tabId: TAB_ID });
      return true;
    },
    startLockRenewal() {
      this.stopLockRenewal();
      this.lockTimer = window.setInterval(() => {
        if (this.isWsLockOwner()) {
          this.writeWsLock();
        } else {
          this.debugLog("lock lost, closing socket", { tabId: TAB_ID });
          this.socket?.close();
        }
      }, WS_LOCK_RENEW_INTERVAL);
    },
    stopLockRenewal() {
      if (this.lockTimer) {
        window.clearInterval(this.lockTimer);
        this.lockTimer = null;
      }
    },
    releaseWsLock() {
      const raw = window.localStorage.getItem(WS_LOCK_KEY);
      if (!raw) return;
      try {
        const current = JSON.parse(raw) as { tabId: string; expiresAt: number };
        if (current.tabId === TAB_ID) {
          window.localStorage.removeItem(WS_LOCK_KEY);
          this.debugLog("lock released", { tabId: TAB_ID });
        }
      } catch {
        window.localStorage.removeItem(WS_LOCK_KEY);
        this.debugLog("lock released: invalid lock");
      }
    },
    setupWsLockEvents() {
      if (this.lockEventsReady) return;
      this.lockEventsReady = true;
      window.addEventListener("pagehide", () => {
        this.releaseWsLock();
      });
      window.addEventListener("beforeunload", () => {
        this.releaseWsLock();
      });
      window.addEventListener("storage", event => {
        if (event.key !== WS_LOCK_KEY || !this.wsBaseUrl) return;
        if (!event.newValue && !this.socket && !this.connecting) {
          this.debugLog("lock removed by another tab, retry connect");
          this.stopReconnectTimer();
          this.connect(this.wsBaseUrl);
        }
      });
    },
    isWsLockOwner() {
      const raw = window.localStorage.getItem(WS_LOCK_KEY);
      if (!raw) return false;
      try {
        const current = JSON.parse(raw) as { tabId: string; expiresAt: number };
        return current.tabId === TAB_ID && current.expiresAt > Date.now();
      } catch {
        return false;
      }
    },
    writeWsLock() {
      window.localStorage.setItem(
        WS_LOCK_KEY,
        JSON.stringify({ tabId: TAB_ID, expiresAt: Date.now() + WS_LOCK_TTL })
      );
    },
    debugLog(message: string, data?: unknown) {
      if (data === undefined) {
        console.debug(WS_LOG_PREFIX, message);
      } else {
        console.debug(WS_LOG_PREFIX, message, data);
      }
    },
    reset() {
      this.disconnect();
      this.unreadCount = 0;
      this.latestUnread = [];
      this.inboxItems = [];
      this.hasNewMessage = false;
    }
  }
});

export function useMessageStoreHook() {
  return useMessageStore(store);
}
