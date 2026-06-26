<script setup lang="ts">
import { onMounted, ref, reactive } from "vue";
import { useRoute } from "vue-router";
import { message } from "@/utils/message";
import { ElMessageBox } from "element-plus";
import { Delete, Refresh, RefreshLeft, Search } from "@element-plus/icons-vue";
import { listJobLog, deleteJobLog, cleanJobLog } from "@/api/job";
import type { SysJobLog } from "@/api/system/types";

defineOptions({ name: "MonitorJobLog" });

const route = useRoute();
const loading = ref(false);
const dataList = ref<SysJobLog[]>([]);
const total = ref(0);

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  jobName: "",
  jobGroup: "",
  jobId: undefined as number | undefined
});

async function loadData() {
  loading.value = true;
  try {
    const res = await listJobLog(query);
    if (res) {
      dataList.value = res.list;
      total.value = res.total;
    }
  } finally {
    loading.value = false;
  }
}

function onSearch() {
  query.pageNum = 1;
  loadData();
}

function onReset() {
  query.jobName = "";
  query.jobGroup = "";
  if (!route.query.jobId) query.jobId = undefined;
  onSearch();
}

async function onClean() {
  await ElMessageBox.confirm("确定清空所有任务日志吗?", "提示", {
    type: "warning"
  });
  await cleanJobLog();
  message("清空成功", { type: "success" });
  loadData();
}

function onDelete(row: SysJobLog) {
  ElMessageBox.confirm("确定删除该条任务日志吗?", "提示", {
    type: "warning"
  })
    .then(async () => {
      const res = await deleteJobLog(String(row.id));
      if (res) {
        message("删除成功", { type: "success" });
        loadData();
      }
    })
    .catch(() => {});
}

const detailVisible = ref(false);
const detailRow = ref<SysJobLog | null>(null);

function openDetail(row: SysJobLog) {
  detailRow.value = row;
  detailVisible.value = true;
}

onMounted(() => {
  if (route.query.jobId) {
    query.jobId = Number(route.query.jobId);
  }
  loadData();
});
</script>

<template>
  <div class="joblog-page">
    <el-header class="flex justify-between">
      <div class="left-box common-header">
        <h3 class="title">调度日志</h3>
        <p class="desc">查看系统任务调度日志</p>
      </div>
      <div class="right-box flex items-center">
        <el-icon class="reload-btn mr-4 btn" @click="loadData">
          <Refresh />
        </el-icon>
        <el-button type="danger" plain @click="onClean">
          <el-icon size="16" class="mr-1">
            <Delete />
          </el-icon>
          清空
        </el-button>
      </div>
    </el-header>

    <el-header class="search-header">
      <el-form :inline="true" :model="query" class="search-form">
        <el-form-item label="任务名称">
          <el-input
            v-model="query.jobName"
            placeholder="请输入任务名称"
            clearable
            style="width: 200px"
            @keyup.enter="onSearch"
          />
        </el-form-item>
        <el-form-item label="任务组名">
          <el-input
            v-model="query.jobGroup"
            placeholder="请输入任务组名"
            clearable
            style="width: 200px"
            @keyup.enter="onSearch"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="onSearch">
            <el-icon size="16" class="mr-1">
              <Search />
            </el-icon>
            搜索
          </el-button>
          <el-button type="info" @click="onReset">
            <el-icon size="14" class="mr-1"><RefreshLeft /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-header>

    <el-main>
      <div class="table-box">
        <el-table v-loading="loading" :data="dataList" border stripe>
          <el-table-column prop="jobName" label="任务名称" min-width="120" />
          <el-table-column prop="jobGroup" label="任务组名" min-width="100" />
          <el-table-column
            prop="invokeTarget"
            label="调用目标"
            min-width="180"
            show-overflow-tooltip
          />
          <el-table-column
            prop="jobMessage"
            label="调用信息"
            min-width="180"
            show-overflow-tooltip
          />
          <el-table-column label="状态" width="80">
            <template #default="{ row }">
              <el-tag :type="row.status === 0 ? 'success' : 'danger'">
                {{ row.status === 0 ? "正常" : "异常" }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column
            prop="exceptionInfo"
            label="异常信息"
            min-width="200"
            show-overflow-tooltip
          />
          <el-table-column prop="createTime" label="创建时间" width="170" />
          <el-table-column label="操作" width="140" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="openDetail(row as any)"
                >详情</el-button
              >
              <el-button link type="danger" @click="onDelete(row as any)">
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
          @current-change="loadData"
          @size-change="onSearch"
        />
      </div>
    </el-main>

    <el-dialog
      v-model="detailVisible"
      title="任务日志详情"
      width="720px"
      destroy-on-close
    >
      <el-descriptions v-if="detailRow" :column="1" border>
        <el-descriptions-item label="任务名称">
          {{ detailRow.jobName }}
        </el-descriptions-item>
        <el-descriptions-item label="任务组名">
          {{ detailRow.jobGroup }}
        </el-descriptions-item>
        <el-descriptions-item label="调用目标">
          {{ detailRow.invokeTarget }}
        </el-descriptions-item>
        <el-descriptions-item label="调用信息">
          <pre class="whitespace-pre-wrap break-all m-0">{{
            detailRow.jobMessage || "-"
          }}</pre>
        </el-descriptions-item>
        <el-descriptions-item v-if="detailRow.exceptionInfo" label="异常信息">
          <pre class="whitespace-pre-wrap break-all m-0 text-red-500">{{
            detailRow.exceptionInfo
          }}</pre>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">
          {{ detailRow.createTime }}
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<style scoped lang="scss">
.joblog-page {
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

  .search-header {
    height: auto;

    .search-form {
      padding: 16px;
      background: #fff;
      border-radius: 4px;
    }

    .el-form-item {
      margin-bottom: 0;
    }
  }

  .el-main {
    height: calc(100% - 138px);
    padding: 16px 16px 0;
  }

  .table-box {
    height: calc(100% - 64px);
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
