<script setup lang="ts">
import { onMounted, reactive, ref } from "vue";
import { ElMessageBox } from "element-plus";
import { Delete, Refresh, RefreshLeft, Search } from "@element-plus/icons-vue";
import { message } from "@/utils/message";
import { cleanLoginLog, listLoginLog } from "@/api/system/log";
import type { SysLoginLog, SysLoginLogQuery } from "@/api/system/types";

defineOptions({
  name: "MonitorLoginLog"
});

const loading = ref(false);
const dataList = ref<SysLoginLog[]>([]);
const total = ref(0);

const query = reactive<SysLoginLogQuery>({
  pageNum: 1,
  pageSize: 10,
  username: "",
  ipaddr: "",
  status: undefined
});

async function loadData() {
  loading.value = true;
  try {
    const res = await listLoginLog(query);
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
  query.username = "";
  query.ipaddr = "";
  query.status = undefined;
  loadData();
}

async function handleClean() {
  await ElMessageBox.confirm("确定清空所有登录日志吗?", "提示", {
    type: "warning"
  });
  await cleanLoginLog();
  message("清空成功", { type: "success" });
  loadData();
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
  <div v-loading="loading" class="loginlog-page">
    <el-header class="flex justify-between">
      <div class="left-box common-header">
        <h3 class="title">登录日志</h3>
        <p class="desc">查看系统登录访问记录</p>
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
    </el-header>

    <el-header class="search-header">
      <el-form :inline="true" :model="query" class="search-form">
        <el-form-item label="登录账号">
          <el-input
            v-model="query.username"
            clearable
            placeholder="请输入登录账号"
            style="width: 200px"
            @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item label="登录IP">
          <el-input
            v-model="query.ipaddr"
            clearable
            placeholder="请输入登录IP"
            style="width: 200px"
            @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select
            v-model="query.status"
            clearable
            placeholder="全部"
            style="width: 140px"
            @change="handleQuery"
          >
            <el-option label="成功" :value="0" />
            <el-option label="失败" :value="1" />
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
    </el-header>

    <el-main>
      <div class="table-box">
        <el-table :data="dataList" border height="100%">
          <el-table-column
            prop="username"
            label="登录账号"
            min-width="120"
            show-overflow-tooltip
          />
          <el-table-column
            prop="ipaddr"
            label="IP 地址"
            min-width="120"
            show-overflow-tooltip
          />
          <el-table-column
            prop="loginLocation"
            label="登录地点"
            min-width="120"
            show-overflow-tooltip
          />
          <el-table-column
            prop="os"
            label="操作系统"
            min-width="100"
            show-overflow-tooltip
          />
          <el-table-column
            prop="browser"
            label="浏览器"
            min-width="100"
            show-overflow-tooltip
          />
          <el-table-column label="状态" width="82" align="center">
            <template #default="{ row }">
              <el-tag :type="row.status === 0 ? 'success' : 'danger'">
                {{ row.status === 0 ? "成功" : "失败" }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column
            prop="msg"
            label="操作信息"
            min-width="180"
            show-overflow-tooltip
          />
          <el-table-column
            prop="loginTime"
            label="登录时间"
            min-width="170"
            show-overflow-tooltip
          />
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
  </div>
</template>

<style scoped lang="scss">
.loginlog-page {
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
