<script setup lang="ts">
import { computed, onMounted, ref } from "vue";
import BellIcon from "~icons/ep/bell";
import { useMessageStoreHook } from "@/store/modules/message";
import type { ReceiverDetailVo } from "@/api/system/types";

defineOptions({ name: "LayNotice" });

const messageStore = useMessageStoreHook();
const wsBaseUrl =
  (location.protocol === "https:" ? "wss://" : "ws://") + location.host;

const noticeList = computed(() => messageStore.inboxItems);
const badgeCount = computed(() => messageStore.unreadCount);
const isPulsing = computed(() => messageStore.hasNewMessage);

const detailVisible = ref(false);
const detailRow = ref<ReceiverDetailVo | null>(null);

async function openDetail(item: ReceiverDetailVo) {
  detailRow.value = item;
  detailVisible.value = true;
  if (item.id && item.isRead === 0) {
    await messageStore.markRead(item.id);
  }
}

function handleDropdownVisible(visible: boolean) {
  if (!visible) return;
  messageStore.clearNewMessagePulse();
  messageStore.refreshInbox();
  messageStore.refreshUnreadCount();
}

onMounted(() => {
  messageStore.bootstrap(wsBaseUrl);
});
</script>

<template>
  <el-dropdown
    trigger="click"
    placement="bottom-end"
    @visible-change="handleDropdownVisible"
  >
    <span
      :class="[
        'dropdown-badge',
        'navbar-bg-hover',
        'select-none',
        Number(badgeCount) !== 0 && 'mr-[10px]',
        isPulsing && 'is-pulsing'
      ]"
    >
      <el-badge
        :value="Number(badgeCount) === 0 ? '' : badgeCount"
        :max="99"
        :class="{ 'has-unread': Number(badgeCount) > 0 }"
      >
        <span class="header-notice-icon">
          <IconifyIconOffline :icon="BellIcon" />
        </span>
      </el-badge>
    </span>
    <template #dropdown>
      <el-dropdown-menu>
        <div
          class="notice-panel"
          :style="{ width: noticeList.length === 0 ? '220px' : '380px' }"
        >
          <div class="notice-panel-header">
            <span class="notice-panel-title">通知</span>
            <span v-if="badgeCount > 0" class="notice-panel-count">
              {{ badgeCount }} 条未读
            </span>
            <span v-else class="notice-panel-muted">全部已读</span>
          </div>
          <el-scrollbar max-height="380px">
            <el-empty
              v-if="noticeList.length === 0"
              description="暂无通知"
              :image-size="60"
            />
            <ul v-else class="notice-list">
              <li
                v-for="item in noticeList"
                :key="item.messageId + '-' + item.id"
                class="notice-item"
                :class="{ 'is-unread': item.isRead === 0 }"
                @click="openDetail(item)"
              >
                <div class="notice-item-head">
                  <div class="notice-item-title">{{ item.title || "通知" }}</div>
                  <el-tag
                    size="small"
                    :type="item.isRead === 0 ? 'primary' : 'info'"
                    effect="plain"
                  >
                    {{ item.isRead === 0 ? "未读" : "已读" }}
                  </el-tag>
                </div>
                <div class="notice-item-content">{{ item.content || "-" }}</div>
                <div class="notice-item-time">{{ item.pushTime || "-" }}</div>
              </li>
            </ul>
          </el-scrollbar>
        </div>
      </el-dropdown-menu>
    </template>
  </el-dropdown>

  <el-dialog
    v-model="detailVisible"
    :title="detailRow?.title || '通知详情'"
    width="520px"
    destroy-on-close
  >
    <div v-if="detailRow" class="notice-detail">
      <div class="notice-detail-content">{{ detailRow.content || "-" }}</div>
      <div class="notice-detail-meta">
        <span>推送时间：{{ detailRow.pushTime || "-" }}</span>
      </div>
      <div v-if="detailRow.link" class="notice-detail-link">
        <el-link :href="detailRow.link" target="_blank" type="primary">
          查看链接：{{ detailRow.link }}
        </el-link>
      </div>
    </div>
  </el-dialog>
</template>

<style lang="scss" scoped>
.dropdown-badge {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 40px;
  height: 48px;
  cursor: pointer;

  .header-notice-icon {
    font-size: 18px;
  }

  &.is-pulsing {
    :deep(.el-badge__content) {
      animation: notice-pulse 0.7s ease-out 2;
    }
  }
}

.notice-panel {
  padding: 8px 0 0;

  .notice-panel-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 4px 16px 8px;
    border-bottom: 1px solid var(--el-border-color-lighter);

    .notice-panel-title {
      font-size: 14px;
      font-weight: 600;
      color: var(--el-text-color-primary);
    }

    .notice-panel-count {
      font-size: 12px;
      color: var(--el-color-primary);
    }

    .notice-panel-muted {
      font-size: 12px;
      color: var(--el-text-color-secondary);
    }
  }

  .notice-list {
    list-style: none;
    margin: 0;
    padding: 0;
  }

  .notice-item {
    padding: 12px 16px;
    border-bottom: 1px solid var(--el-border-color-lighter);
    cursor: pointer;
    opacity: 0.72;
    transition:
      background-color 0.15s,
      opacity 0.15s;

    &:hover {
      background-color: var(--el-fill-color-light);
      opacity: 1;
    }

    &.is-unread {
      opacity: 1;
      background: var(--el-color-primary-light-9);

      .notice-item-title::before {
        content: "";
        display: inline-block;
        width: 6px;
        height: 6px;
        margin-right: 6px;
        border-radius: 50%;
        background-color: var(--el-color-primary);
        vertical-align: middle;
      }
    }

    .notice-item-head {
      display: flex;
      align-items: center;
      justify-content: space-between;
      gap: 12px;
      margin-bottom: 4px;
    }

    .notice-item-title {
      flex: 1;
      min-width: 0;
      font-size: 14px;
      font-weight: 500;
      color: var(--el-text-color-primary);
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }

    .notice-item-content {
      font-size: 12px;
      color: var(--el-text-color-regular);
      line-height: 1.5;
      display: -webkit-box;
      overflow: hidden;
      text-overflow: ellipsis;
      -webkit-line-clamp: 2;
      -webkit-box-orient: vertical;
      margin-bottom: 4px;
    }

    .notice-item-time {
      font-size: 11px;
      color: var(--el-text-color-secondary);
    }
  }
}

.notice-detail {
  font-size: 14px;
  line-height: 1.6;

  .notice-detail-content {
    margin-bottom: 16px;
    white-space: pre-wrap;
    word-break: break-word;
  }

  .notice-detail-meta {
    font-size: 12px;
    color: var(--el-text-color-secondary);
    margin-bottom: 8px;
  }

  .notice-detail-link {
    margin-top: 8px;
  }
}

@keyframes notice-pulse {
  0% {
    transform: scale(1);
    box-shadow: 0 0 0 0 rgb(245 108 108 / 45%);
  }
  55% {
    transform: scale(1.12);
    box-shadow: 0 0 0 8px rgb(245 108 108 / 0%);
  }
  100% {
    transform: scale(1);
    box-shadow: 0 0 0 0 rgb(245 108 108 / 0%);
  }
}
</style>
