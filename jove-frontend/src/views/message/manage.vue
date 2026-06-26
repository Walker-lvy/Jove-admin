<script setup lang="ts">
import { onMounted, reactive, ref } from "vue";
import { ElMessage, ElMessageBox } from "element-plus";
import {
  Delete,
  Edit,
  Plus,
  Promotion,
  Refresh,
  RefreshLeft
} from "@element-plus/icons-vue";
import {
  cancelMessage,
  deleteMessage,
  manageListMessage,
  manageMessageDetail,
  manageMessageReceivers,
  revokeMessage,
  sendDraftMessage
} from "@/api/message";
import type {
  MessageDetailVo,
  MessageQuery,
  ReceiverDetailVo,
  SendStatus
} from "@/api/system/types";
import MessageSendDialog from "./components/MessageSendDialog.vue";

defineOptions({ name: "MessageNotice" });

const loading = ref(false);
const dataList = ref<MessageDetailVo[]>([]);
const total = ref(0);

const query = reactive<MessageQuery & { pageNum: number; pageSize: number }>({
  pageNum: 1,
  pageSize: 10,
  title: "",
  msgCategory: "",
  sendType: undefined,
  sendStatus: undefined
});

const categoryMap: Record<string, { text: string; tag: string }> = {
  notice: { text: "通知", tag: "warning" },
  message: { text: "消息", tag: "primary" },
  event: { text: "事件", tag: "info" }
};

const sendStatusMap: Record<SendStatus, { text: string; tag: string }> = {
  DRAFT: { text: "草稿", tag: "info" },
  PENDING: { text: "待发送", tag: "warning" },
  SENDING: { text: "发送中", tag: "primary" },
  SENT: { text: "已发送", tag: "success" },
  CANCELLED: { text: "已取消", tag: "info" },
  FAILED: { text: "发送失败", tag: "danger" }
};

async function loadData() {
  loading.value = true;
  try {
    const res = await manageListMessage(query);
    dataList.value = res.list || [];
    total.value = res.total || 0;
  } finally {
    loading.value = false;
  }
}

function handleSizeChange(size: number) {
  query.pageSize = size;
  query.pageNum = 1;
  loadData();
}
function handleCurrentChange(page: number) {
  query.pageNum = page;
  loadData();
}

function resetQuery() {
  query.pageNum = 1;
  query.pageSize = 10;
  query.title = "";
  query.msgCategory = "";
  query.sendType = undefined;
  query.sendStatus = undefined;
  loadData();
}

function onRevoke(row: MessageDetailVo) {
  if (row.sendStatus !== "SENT") {
    ElMessage.warning("只有已发送消息可撤回");
    return;
  }
  ElMessageBox.confirm(
    `确定撤回消息「${row.title}」吗?撤回后接收方将无法查看。`,
    "提示",
    { type: "warning" }
  )
    .then(async () => {
      await revokeMessage(row.id);
      ElMessage.success("撤回成功");
      loadData();
    })
    .catch(() => {});
}

function onCancel(row: MessageDetailVo) {
  if (row.sendType !== "SCHEDULED" || row.sendStatus !== "PENDING") {
    ElMessage.warning("只有待发送的定时消息可取消");
    return;
  }
  ElMessageBox.confirm(`确定取消定时消息「${row.title}」吗?`, "提示", {
    type: "warning"
  })
    .then(async () => {
      await cancelMessage(row.id);
      ElMessage.success("已取消");
      loadData();
    })
    .catch(() => {});
}

function onDelete(row: MessageDetailVo) {
  ElMessageBox.confirm(`确定删除消息「${row.title}」吗?`, "提示", {
    type: "warning"
  })
    .then(async () => {
      await deleteMessage(row.id);
      ElMessage.success("删除成功");
      loadData();
    })
    .catch(() => {});
}

const detailVisible = ref(false);
const detailRow = ref<MessageDetailVo | null>(null);

async function onShowDetail(row: MessageDetailVo) {
  const detail = (await manageMessageDetail(
    row.id
  )) as unknown as MessageDetailVo;
  detailRow.value = detail;
  detailVisible.value = true;
}

const receiversVisible = ref(false);
const receivers = ref<ReceiverDetailVo[]>([]);
const receiversTotal = ref(0);
const receiverMessageId = ref<number | null>(null);
const receiverPage = reactive({ pageNum: 1, pageSize: 10 });

async function onShowReceivers(row: MessageDetailVo) {
  receiversVisible.value = true;
  receiverMessageId.value = row.id;
  receiverPage.pageNum = 1;
  await loadReceivers(row.id);
}

async function loadReceivers(messageId: number) {
  const res = await manageMessageReceivers(messageId, receiverPage);
  receivers.value = res.list || [];
  receiversTotal.value = res.total || 0;
}

function handleReceiverSizeChange(size: number) {
  receiverPage.pageSize = size;
  receiverPage.pageNum = 1;
  if (receiverMessageId.value) loadReceivers(receiverMessageId.value);
}

function handleReceiverCurrentChange(page: number) {
  receiverPage.pageNum = page;
  if (receiverMessageId.value) loadReceivers(receiverMessageId.value);
}

const sendDialogRef = ref<InstanceType<typeof MessageSendDialog>>();
function onCreate() {
  sendDialogRef.value?.open();
}

async function onEditDraft(row: MessageDetailVo) {
  const detail = await manageMessageDetail(row.id);
  if (detail.sendStatus !== "DRAFT") {
    ElMessage.warning("只有草稿状态可编辑");
    loadData();
    return;
  }
  sendDialogRef.value?.open(detail);
}

function onSendDraft(row: MessageDetailVo) {
  if (row.sendStatus !== "DRAFT") {
    ElMessage.warning("只有草稿状态可发送");
    return;
  }
  ElMessageBox.confirm(
    `确定发送草稿「${row.title}」吗?立即消息会马上推送,定时消息会进入待发送。`,
    "提示",
    { type: "warning" }
  )
    .then(async () => {
      await sendDraftMessage(row.id);
      ElMessage.success(
        row.sendType === "SCHEDULED" ? "已加入定时队列" : "发送成功"
      );
      loadData();
    })
    .catch(() => {});
}

onMounted(loadData);
</script>

<template>
  <div v-loading="loading" class="message-page">
    <el-header class="flex justify-between">
      <div class="left-box common-header">
        <h3 class="title">通知</h3>
        <p class="desc">管理已发送与待发送的通知</p>
      </div>
      <div class="right-box flex items-center">
        <el-icon class="reload-btn mr-4 btn" @click="loadData">
          <Refresh />
        </el-icon>
        <el-button type="primary" @click="onCreate">
          <el-icon size="16" class="mr-1"><Plus /></el-icon>
          发送消息
        </el-button>
      </div>
    </el-header>

    <el-main>
      <div class="filter-box">
        <el-form inline :model="query">
          <el-form-item label="标题">
            <el-input
              v-model="query.title"
              placeholder="搜索标题"
              clearable
              @keyup.enter="loadData"
            />
          </el-form-item>
          <el-form-item label="分类">
            <el-select
              v-model="query.msgCategory"
              clearable
              placeholder="全部"
              style="width: 180px"
              @change="loadData"
            >
              <el-option value="notice" label="通知" />
              <el-option value="message" label="消息" />
              <el-option value="event" label="事件" />
            </el-select>
          </el-form-item>
          <el-form-item label="发送方式">
            <el-select
              v-model="query.sendType"
              clearable
              placeholder="全部"
              style="width: 180px"
              @change="loadData"
            >
              <el-option value="INSTANT" label="立即" />
              <el-option value="SCHEDULED" label="定时" />
            </el-select>
          </el-form-item>
          <el-form-item label="状态">
            <el-select
              v-model="query.sendStatus"
              clearable
              placeholder="全部"
              style="width: 180px"
              @change="loadData"
            >
              <el-option
                v-for="(v, k) in sendStatusMap"
                :key="k"
                :value="k"
                :label="v.text"
              />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="loadData">查询</el-button>
            <el-button @click="resetQuery">
              <el-icon size="14" class="mr-1"><RefreshLeft /></el-icon>
              重置
            </el-button>
          </el-form-item>
        </el-form>
      </div>

      <div class="table-box">
        <el-table :data="dataList" border height="100%">
          <el-table-column
            prop="title"
            label="消息标题"
            min-width="200"
            show-overflow-tooltip
          />
          <el-table-column label="类型" width="100" align="center">
            <template #default="{ row }">
              <el-tag
                :type="(categoryMap[row.msgCategory]?.tag as any) || 'info'"
                effect="light"
                size="small"
                round
              >
                {{ categoryMap[row.msgCategory]?.text || row.msgCategory }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="发送方式" width="100" align="center">
            <template #default="{ row }">
              {{ row.sendType === "SCHEDULED" ? "定时" : "立即" }}
            </template>
          </el-table-column>
          <el-table-column label="定时时间" width="170" align="center">
            <template #default="{ row }">
              {{ row.scheduledTime || "-" }}
            </template>
          </el-table-column>
          <el-table-column label="接收人" width="100" align="center">
            <template #default="{ row }">
              <el-link
                type="primary"
                :underline="false"
                @click="onShowReceivers(row as MessageDetailVo)"
              >
                {{ row.receiverCount }}
              </el-link>
            </template>
          </el-table-column>
          <el-table-column label="推送状态" width="180" align="center">
            <template #default="{ row }">
              <el-tag size="small" type="success" effect="plain"
                >成功 {{ row.pushSuccess }}</el-tag
              >
              <el-tag size="small" type="warning" effect="plain" class="ml-1"
                >待 {{ row.pushPending }}</el-tag
              >
              <el-tag size="small" type="danger" effect="plain" class="ml-1"
                >失败 {{ row.pushFailed }}</el-tag
              >
            </template>
          </el-table-column>
          <el-table-column label="已读/撤回" width="120" align="center">
            <template #default="{ row }">
              <span class="text-blue-500">{{ row.readCount }}</span>
              /
              <span class="text-orange-500">{{ row.revokedCount }}</span>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="100" align="center">
            <template #default="{ row }">
              <el-tag
                :type="
                  (sendStatusMap[row.sendStatus as SendStatus]?.tag as any) ||
                  'info'
                "
                effect="light"
                size="small"
                round
              >
                {{
                  sendStatusMap[row.sendStatus as SendStatus]?.text ||
                  row.sendStatus
                }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column
            prop="createTime"
            label="创建时间"
            width="170"
            show-overflow-tooltip
          />
          <el-table-column
            label="操作"
            width="320"
            align="center"
            fixed="right"
          >
            <template #default="{ row }">
              <el-button
                link
                type="primary"
                @click="onShowDetail(row as MessageDetailVo)"
                >详情</el-button
              >
              <el-button
                v-if="row.sendStatus === 'DRAFT'"
                link
                type="primary"
                @click="onEditDraft(row as MessageDetailVo)"
              >
                <el-icon size="15" class="mr-1">
                  <Edit />
                </el-icon>
                编辑
              </el-button>
              <el-button
                v-if="row.sendStatus === 'DRAFT'"
                link
                type="success"
                @click="onSendDraft(row as MessageDetailVo)"
              >
                <el-icon size="15" class="mr-1">
                  <Promotion />
                </el-icon>
                发送
              </el-button>
              <el-button
                v-if="
                  row.sendType === 'SCHEDULED' && row.sendStatus === 'PENDING'
                "
                link
                type="warning"
                @click="onCancel(row as MessageDetailVo)"
              >
                取消
              </el-button>
              <el-button
                link
                type="danger"
                @click="onDelete(row as MessageDetailVo)"
              >
                <el-icon size="15" class="mr-1">
                  <Delete />
                </el-icon>
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <div class="page-box">
        <el-pagination
          v-model:current-page="query.pageNum"
          v-model:page-size="query.pageSize"
          :total="total"
          :page-sizes="[10, 20, 50, 100]"
          background
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-main>

    <MessageSendDialog ref="sendDialogRef" @success="loadData" />

    <el-dialog
      v-model="detailVisible"
      title="消息详情"
      width="640px"
      destroy-on-close
    >
      <el-descriptions v-if="detailRow" :column="1" border>
        <el-descriptions-item label="标题">{{
          detailRow.title
        }}</el-descriptions-item>
        <el-descriptions-item label="内容">{{
          detailRow.content
        }}</el-descriptions-item>
        <el-descriptions-item label="分类">
          <el-tag
            :type="
              (categoryMap[detailRow.msgCategory || '']?.tag as any) || 'info'
            "
          >
            {{
              categoryMap[detailRow.msgCategory || ""]?.text ||
              detailRow.msgCategory
            }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="发送人">
          {{ detailRow.senderName || "-" }}
        </el-descriptions-item>
        <el-descriptions-item label="发送方式">
          {{ detailRow.sendType === "SCHEDULED" ? "定时" : "立即" }}
        </el-descriptions-item>
        <el-descriptions-item v-if="detailRow.scheduledTime" label="定时时间">
          {{ detailRow.scheduledTime }}
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag
            :type="(sendStatusMap[detailRow.sendStatus]?.tag as any) || 'info'"
          >
            {{
              sendStatusMap[detailRow.sendStatus]?.text || detailRow.sendStatus
            }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="链接">
          <el-link
            v-if="detailRow.link"
            :href="detailRow.link"
            target="_blank"
            type="primary"
          >
            {{ detailRow.link }}
          </el-link>
          <span v-else>-</span>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">{{
          detailRow.createTime
        }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <el-dialog
      v-model="receiversVisible"
      title="接收人列表"
      width="780px"
      destroy-on-close
    >
      <el-table :data="receivers" border>
        <el-table-column prop="username" label="账号" min-width="120" />
        <el-table-column prop="nickname" label="昵称" min-width="120" />
        <el-table-column prop="deptName" label="部门" min-width="120" />
        <el-table-column label="推送" width="100" align="center">
          <template #default="{ row }">
            <el-tag
              :type="
                row.pushStatus === 'SUCCESS'
                  ? 'success'
                  : row.pushStatus === 'FAILED'
                    ? 'danger'
                    : 'warning'
              "
              size="small"
            >
              {{
                row.pushStatus === "SUCCESS"
                  ? "成功"
                  : row.pushStatus === "FAILED"
                    ? "失败"
                    : "待"
              }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="已读" width="80" align="center">
          <template #default="{ row }">
            {{ row.isRead === 1 ? "是" : "否" }}
          </template>
        </el-table-column>
        <el-table-column label="撤回" width="80" align="center">
          <template #default="{ row }">
            {{ row.isRevoked === 1 ? "是" : "否" }}
          </template>
        </el-table-column>
      </el-table>
      <div class="page-box">
        <el-pagination
          v-model:current-page="receiverPage.pageNum"
          v-model:page-size="receiverPage.pageSize"
          :total="receiversTotal"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          @size-change="handleReceiverSizeChange"
          @current-change="handleReceiverCurrentChange"
        />
      </div>
    </el-dialog>
  </div>
</template>

<style scoped lang="scss">
.message-page {
  height: 100%;
  overflow: hidden;
  .reload-btn {
    font-size: 20px;
    cursor: pointer;
    color: var(--ash_deep);
    &:hover {
      color: var(--theme);
    }
  }
  .el-main {
    height: calc(100% - 70px);
    padding: 0 16px;
  }
  .filter-box {
    background: var(--el-bg-color);
    padding: 12px 0 0;
  }
  .table-box {
    height: calc(100% - 130px);
    overflow: auto;
  }
  .page-box {
    display: flex;
    justify-content: center;
    width: 100%;
    padding: 16px 0;
  }
}
</style>
