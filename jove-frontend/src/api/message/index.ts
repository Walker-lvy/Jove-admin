import { http } from "@/utils/http";
import type {
  PageQuery,
  PageResult,
  MessageDetailVo,
  MessageQuery,
  ReceiverDetailVo,
  SendMessageForm
} from "../system/types";

export function sendMessage(data: SendMessageForm) {
  return http.request<number>("post", "/message/manage/send", { data });
}

export function saveDraftMessage(data: SendMessageForm) {
  return http.request<number>("post", "/message/manage/draft", { data });
}

export function updateDraftMessage(id: number, data: SendMessageForm) {
  return http.request<void>("put", `/message/manage/${id}/draft`, { data });
}

export function sendDraftMessage(id: number) {
  return http.request<void>("put", `/message/manage/${id}/send`);
}

export function manageListMessage(params: MessageQuery & PageQuery) {
  return http.request<PageResult<MessageDetailVo>>(
    "get",
    "/message/manage/list",
    { params }
  );
}

export function manageMessageDetail(id: number) {
  return http.request<MessageDetailVo>("get", `/message/manage/${id}`);
}

export function manageMessageReceivers(id: number, params: PageQuery) {
  return http.request<PageResult<ReceiverDetailVo>>(
    "get",
    `/message/manage/${id}/receivers`,
    { params }
  );
}

export function cancelMessage(id: number) {
  return http.request<void>("put", `/message/manage/${id}/cancel`);
}

export function revokeMessage(id: number) {
  return http.request<void>("put", `/message/manage/${id}/revoke`);
}

export function deleteMessage(id: number) {
  return http.request<void>("delete", `/message/manage/${id}`);
}

export function inboxListMessage(
  params: PageQuery & { isRead?: number; isOfflinePull?: boolean }
) {
  return http.request<PageResult<ReceiverDetailVo>>(
    "get",
    "/message/inbox/list",
    { params }
  );
}

export function inboxUnreadCount() {
  return http.request<number>("get", "/message/inbox/unread/count");
}

export function markInboxRead(receiverId: number) {
  return http.request<void>("put", `/message/inbox/${receiverId}/read`);
}
