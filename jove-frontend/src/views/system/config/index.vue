<script setup lang="ts">
import { onMounted, reactive, ref } from "vue";
import { ElMessageBox } from "element-plus";
import {
  Delete,
  Edit,
  Plus,
  Refresh,
  RefreshLeft,
  Search
} from "@element-plus/icons-vue";
import { message } from "@/utils/message";
import {
  listConfig,
  getConfig,
  addConfig,
  updateConfig,
  deleteConfig
} from "@/api/system/config";
import type {
  SysConfig,
  SysConfigForm,
  SysConfigQuery
} from "@/api/system/types";

defineOptions({ name: "SystemConfig" });

const loading = ref(false);
const submitLoading = ref(false);
const dataList = ref<SysConfig[]>([]);
const total = ref(0);
const dialogVisible = ref(false);
const dialogTitle = ref("");
const formRef = ref();

const query = reactive<SysConfigQuery>({
  pageNum: 1,
  pageSize: 10,
  configName: "",
  configKey: "",
  configType: undefined
});

const form = reactive<SysConfigForm>({
  id: undefined,
  configName: "",
  configKey: "",
  configValue: "",
  configType: "N",
  remark: ""
});

const formRules = {
  configName: [{ required: true, message: "请输入参数名称", trigger: "blur" }],
  configKey: [{ required: true, message: "请输入参数键名", trigger: "blur" }],
  configValue: [{ required: true, message: "请输入参数键值", trigger: "blur" }]
};

const configTypeMap: Record<
  string,
  { text: string; tag: "primary" | "success" | "warning" | "info" | "danger" }
> = {
  Y: { text: "系统参数", tag: "danger" },
  N: { text: "业务参数", tag: "info" }
};

function normalizePage<T>(res: { list?: T[]; total?: number } | T[]) {
  if (Array.isArray(res)) {
    return { list: res, total: res.length };
  }
  return {
    list: res.list ?? [],
    total: res.total ?? 0
  };
}

async function loadData() {
  loading.value = true;
  try {
    const res = await listConfig(query);
    const page = normalizePage<SysConfig>(res);
    dataList.value = page.list;
    total.value = page.total;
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
  query.configName = "";
  query.configKey = "";
  query.configType = undefined;
  loadData();
}

function resetForm() {
  form.id = undefined;
  form.configName = "";
  form.configKey = "";
  form.configValue = "";
  form.configType = "N";
  form.remark = "";
  formRef.value?.clearValidate();
}

function openAdd() {
  resetForm();
  dialogTitle.value = "新增参数";
  dialogVisible.value = true;
}

type TableRow = SysConfig | Record<string, any>;

async function openEdit(row: TableRow) {
  const item = row as SysConfig;
  resetForm();
  const res = await getConfig(item.id);
  if (!res) {
    message("操作失败", { type: "error" });
    return;
  }
  Object.assign(form, res);
  dialogTitle.value = "编辑参数";
  dialogVisible.value = true;
}

async function submitForm() {
  if (!formRef.value) return;
  await formRef.value.validate(async (valid: boolean) => {
    if (!valid) return;
    submitLoading.value = true;
    try {
      const api = form.id ? updateConfig : addConfig;
      await api({ ...form });
      message(`${form.id ? "修改" : "新增"}成功`, { type: "success" });
      dialogVisible.value = false;
      loadData();
    } finally {
      submitLoading.value = false;
    }
  });
}

async function handleDelete(row: TableRow) {
  const item = row as SysConfig;
  await ElMessageBox.confirm(`确定删除参数「${item.configName}」吗？`, "提示", {
    type: "warning"
  }).catch(() => {});
  await deleteConfig(String(item.id));
  message("删除成功", { type: "success" });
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

onMounted(loadData);
</script>

<template>
  <div v-loading="loading" class="config-page">
    <el-header class="flex justify-between">
      <div class="left-box common-header">
        <h3 class="title">参数配置</h3>
        <p class="desc">管理系统参数与配置项</p>
      </div>
      <div class="right-box flex items-center">
        <el-icon class="reload-btn mr-4 btn" @click="loadData">
          <Refresh />
        </el-icon>
        <el-button type="primary" @click="openAdd">
          <el-icon size="16" class="mr-1">
            <Plus />
          </el-icon>
          新增参数
        </el-button>
      </div>
    </el-header>

    <el-header class="search-header">
      <el-form :inline="true" :model="query" class="search-form">
        <el-form-item label="参数名称">
          <el-input
            v-model="query.configName"
            placeholder="参数名称"
            clearable
            style="width: 200px"
            @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item label="参数键名">
          <el-input
            v-model="query.configKey"
            placeholder="参数键名"
            clearable
            style="width: 200px"
            @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item label="参数类型">
          <el-select
            v-model="query.configType"
            clearable
            placeholder="全部"
            style="width: 140px"
            @change="handleQuery"
          >
            <el-option label="系统参数" value="Y" />
            <el-option label="业务参数" value="N" />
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
        <el-table
          v-loading="loading"
          :data="dataList"
          border
          height="100%"
          stripe
        >
          <el-table-column prop="configName" label="参数名称" min-width="180" />
          <el-table-column prop="configKey" label="参数键名" min-width="160" />
          <el-table-column
            prop="configValue"
            label="参数键值"
            min-width="200"
            show-overflow-tooltip
          />
          <el-table-column label="参数类型" align="center" width="100">
            <template #default="{ row }">
              <el-tag :type="configTypeMap[row.configType]?.tag">
                {{ configTypeMap[row.configType]?.text ?? row.configType }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column
            prop="remark"
            label="备注"
            min-width="180"
            show-overflow-tooltip
          />
          <el-table-column prop="createTime" label="创建时间" width="170" />
          <el-table-column
            label="操作"
            width="180"
            fixed="right"
            align="center"
          >
            <template #default="{ row }">
              <el-button link type="primary" @click="openEdit(row)">
                <el-icon size="15" class="mr-1">
                  <Edit />
                </el-icon>
                编辑
              </el-button>
              <el-button link type="danger" @click="handleDelete(row)">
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

    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      destroy-on-close
      @closed="resetForm"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="formRules"
        label-width="100px"
      >
        <el-form-item label="参数名称" prop="configName">
          <el-input v-model="form.configName" />
        </el-form-item>
        <el-form-item label="参数键名" prop="configKey">
          <el-input v-model="form.configKey" :disabled="!!form.id" />
        </el-form-item>
        <el-form-item label="参数键值" prop="configValue">
          <el-input v-model="form.configValue" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="参数类型">
          <el-radio-group v-model="form.configType">
            <el-radio value="Y">系统参数</el-radio>
            <el-radio value="N">业务参数</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button type="info" @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="submitForm">
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped lang="scss">
.config-page {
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
