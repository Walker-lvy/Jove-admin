<script setup lang="ts">
import { onMounted, reactive, ref } from "vue";
import { ElMessageBox } from "element-plus";
import { Delete, Refresh, RefreshLeft, Search } from "@element-plus/icons-vue";
import { message } from "@/utils/message";
import { listOperLog, cleanOperLog } from "@/api/system/log";
import type { SysOperLog, SysOperLogQuery } from "@/api/system/types";

defineOptions({ name: "MonitorOperLog" });

const loading = ref(false);
const dataList = ref<SysOperLog[]>([]);
const total = ref(0);

const query = reactive<SysOperLogQuery>({
  pageNum: 1,
  pageSize: 10,
  title: "",
  operName: "",
  businessType: undefined,
  status: undefined
});

const businessTypeMap: Record<number, string> = {
  0: "新增",
  1: "删除",
  2: "修改",
  3: "查询",
  4: "导出",
  5: "导入",
  6: "清空"
};

const methodColorMap: Record<string, string> = {
  GET: "primary",
  POST: "success",
  PUT: "warning",
  DELETE: "danger"
};

type TableRow = SysOperLog | Record<string, any>;

async function loadData() {
  loading.value = true;
  try {
    const res = await listOperLog(query);
    if (res) {
      dataList.value = res.list;
      total.value = res.total;
    }
  } finally {
    loading.value = false;
  }
}

function handleQuery() {
  query.pageNum = 1;
  loadData();
}

function resetQuery() {
  query.pageNum = 1;
  query.pageSize = 10;
  query.title = "";
  query.operName = "";
  query.businessType = undefined;
  query.status = undefined;
  loadData();
}

async function handleClean() {
  await ElMessageBox.confirm("确定清空所有操作日志吗?", "提示", {
    type: "warning"
  });
  await cleanOperLog();
  message("清空成功", { type: "success" });
  loadData();
}

const detailVisible = ref(false);
const detailRow = ref<SysOperLog | null>(null);

function openDetail(row: TableRow) {
  detailRow.value = row as SysOperLog;
  detailVisible.value = true;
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

onMounted(() => {
  loadData();
});
</script>

<template>
  <div class="operlog-page">
    <div class="flex justify-between header-bar">
      <div class="left-box common-header">
        <h3 class="title">操作日志</h3>
        <p class="desc">查看系统操作行为记录</p>
      </div>
      <div class="right-box flex items-center">
        <el-icon class="reload-btn mr-4 btn" @click="loadData">
          <Refresh />
        </el-icon>
        <el-button type="danger" plain @click="handleClean">
          <el-icon size="16" class="mr-1">
            <Delete />
          </el-icon>
          清空
        </el-button>
      </div>
    </div>

    <div class="search-header">
      <el-form :inline="true" :model="query" class="search-form">
        <el-form-item label="操作模块">
          <el-input
            v-model="query.title"
            placeholder="请输入操作模块"
            clearable
            style="width: 200px"
            @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item label="操作人">
          <el-input
            v-model="query.operName"
            placeholder="请输入操作人"
            clearable
            style="width: 160px"
            @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item label="业务类型">
          <el-select
            v-model="query.businessType"
            clearable
            placeholder="全部"
            style="width: 140px"
            @change="handleQuery"
          >
            <el-option
              v-for="(label, value) in businessTypeMap"
              :key="value"
              :label="label"
              :value="Number(value)"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select
            v-model="query.status"
            clearable
            placeholder="全部"
            style="width: 140px"
            @change="handleQuery"
          >
            <el-option label="正常" :value="0" />
            <el-option label="异常" :value="1" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">
            <el-icon size="16" class="mr-1">
              <Search />
            </el-icon>
            查询
          </el-button>
          <el-button type="info" @click="resetQuery">
            <el-icon size="14" class="mr-1"><RefreshLeft /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </div>

    <div v-loading="loading" class="main-content">
      <div class="table-box">
        <el-table :data="dataList" border stripe>
          <el-table-column
            prop="title"
            label="操作模块"
            min-width="120"
            show-overflow-tooltip
          />
          <el-table-column
            prop="operName"
            label="操作人员"
            min-width="100"
            show-overflow-tooltip
          />
          <el-table-column label="业务类型" width="100" align="center">
            <template #default="{ row }">
              {{ businessTypeMap[row.businessType] ?? "-" }}
            </template>
          </el-table-column>
          <el-table-column label="请求方式" width="100" align="center">
            <template #default="{ row }">
              <el-tag
                :type="(methodColorMap[row.requestMethod] as any) || 'info'"
              >
                {{ row.requestMethod }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column
            prop="operUrl"
            label="操作地址"
            min-width="200"
            show-overflow-tooltip
          />
          <el-table-column
            prop="operIp"
            label="操作IP"
            min-width="120"
            show-overflow-tooltip
          />
          <el-table-column
            prop="operLocation"
            label="操作地点"
            min-width="120"
            show-overflow-tooltip
          />
          <el-table-column label="消耗时长" width="100" align="center">
            <template #default="{ row }"> {{ row.costTime }} ms </template>
          </el-table-column>
          <el-table-column label="状态" width="80" align="center">
            <template #default="{ row }">
              <el-tag :type="row.status === 0 ? 'success' : 'danger'">
                {{ row.status === 0 ? "正常" : "异常" }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column
            prop="operTime"
            label="操作时间"
            width="170"
            show-overflow-tooltip
          />
          <el-table-column
            label="操作"
            width="100"
            fixed="right"
            align="center"
          >
            <template #default="{ row }">
              <el-button link type="primary" @click="openDetail(row)"
                >详情</el-button
              >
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
    </div>
  </div>
</template>

<style scoped lang="scss">
.operlog-page {
  display: flex;
  flex-direction: column;
  height: 100%;
  overflow: hidden;
  background-color: #fff;

  .header-bar {
    padding: 16px 16px 0;
    background-color: #fff;
  }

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
    background-color: #fff;

    .search-form {
      padding: 16px;
      background: #fff;
      border-radius: 4px;
    }

    .el-form-item {
      margin-bottom: 0;
    }
  }

  .main-content {
    flex: 1;
    min-height: 0;
    display: flex;
    flex-direction: column;
    overflow: hidden;
    padding: 16px 16px 0;
  }

  .table-box {
    flex: 1;
    min-height: 0;
    overflow: auto;
  }

  .page-box {
    display: flex;
    justify-content: center;
    width: 100%;
    padding: 16px 0;
    flex-shrink: 0;
  }
}
</style>
