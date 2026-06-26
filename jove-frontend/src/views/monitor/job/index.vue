<script setup lang="ts">
import { onMounted, reactive, ref } from "vue";
import { useRouter } from "vue-router";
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
  listJob,
  getJob,
  addJob,
  updateJob,
  deleteJob,
  changeJobStatus,
  runJob
} from "@/api/job";
import type { SysJob } from "@/api/system/types";

defineOptions({ name: "MonitorJob" });

const router = useRouter();
const loading = ref(false);
const submitLoading = ref(false);
const dataList = ref<SysJob[]>([]);
const total = ref(0);

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  jobName: "",
  jobGroup: "",
  status: undefined as number | undefined
});

const groupOptions = [
  { label: "默认", value: "DEFAULT" },
  { label: "系统", value: "SYSTEM" }
];

const misfireOptions = [
  { label: "立即执行", value: 1 },
  { label: "执行一次", value: 2 },
  { label: "放弃执行", value: 3 }
];

async function loadData() {
  loading.value = true;
  try {
    const res = await listJob(query);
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
  query.jobName = "";
  query.jobGroup = "";
  query.status = undefined;
  loadData();
}

const dialogVisible = ref(false);
const dialogTitle = ref("");
const formRef = ref();
const form = reactive({
  id: undefined as number | undefined,
  jobName: "",
  jobGroup: "DEFAULT",
  invokeTarget: "",
  cronExpression: "",
  misfirePolicy: 1,
  concurrent: 0,
  status: 0,
  remark: ""
});

const formRules = {
  jobName: [{ required: true, message: "请输入任务名称", trigger: "blur" }],
  jobGroup: [{ required: true, message: "请选择任务组名", trigger: "change" }],
  invokeTarget: [
    { required: true, message: "请输入调用目标", trigger: "blur" }
  ],
  cronExpression: [
    { required: true, message: "请输入 cron 表达式", trigger: "blur" }
  ]
};

function resetForm() {
  Object.assign(form, {
    id: undefined,
    jobName: "",
    jobGroup: "DEFAULT",
    invokeTarget: "",
    cronExpression: "",
    misfirePolicy: 1,
    concurrent: 0,
    status: 0,
    remark: ""
  });
  formRef.value?.clearValidate();
}

function openAdd() {
  resetForm();
  dialogTitle.value = "新增任务";
  dialogVisible.value = true;
}

type TableRow = SysJob | Record<string, any>;

async function openEdit(row: TableRow) {
  const job = row as SysJob;
  resetForm();
  const res = await getJob(job.id);
  if (res) {
    Object.assign(form, {
      id: res.id,
      jobName: res.jobName,
      jobGroup: res.jobGroup,
      invokeTarget: res.invokeTarget,
      cronExpression: res.cronExpression,
      misfirePolicy: res.misfirePolicy,
      concurrent: res.concurrent,
      status: res.status,
      remark: res.remark
    });
    dialogTitle.value = "编辑任务";
    dialogVisible.value = true;
  } else {
    message((res as any).msg || "操作失败", { type: "error" });
  }
}

async function submitForm() {
  if (!formRef.value) return;
  await formRef.value.validate(async (valid: boolean) => {
    if (!valid) return;
    submitLoading.value = true;
    try {
      const api = form.id ? updateJob : addJob;
      const res = await api(form);
      if (res) {
        message(form.id ? "修改成功" : "新增成功", { type: "success" });
        dialogVisible.value = false;
        loadData();
      }
    } finally {
      submitLoading.value = false;
    }
  });
}

async function handleDelete(row: TableRow) {
  const job = row as SysJob;
  await ElMessageBox.confirm(`确定删除任务「${job.jobName}」吗?`, "提示", {
    type: "warning"
  });
  const res = await deleteJob(String(job.id));
  if (res) {
    message("删除成功", { type: "success" });
    loadData();
  }
}

async function onRun(row: TableRow) {
  const job = row as SysJob;
  await ElMessageBox.confirm(`确定立即执行一次「${job.jobName}」吗?`, "提示", {
    type: "warning"
  });
  const res = await runJob(job.id, job.jobGroup);
  if (res) {
    message("执行成功", { type: "success" });
  }
}

async function handleStatusChange(row: TableRow) {
  const job = row as SysJob;
  try {
    await changeJobStatus({
      jobId: job.id,
      jobGroup: job.jobGroup,
      status: job.status
    });
    message("状态修改成功", { type: "success" });
  } catch {
    message("状态修改失败", { type: "error" });
    job.status = job.status === 0 ? 1 : 0;
  }
}

function onViewLog(row: TableRow) {
  const job = row as SysJob;
  router.push({ name: "MonitorJobLog", query: { jobId: job.id } });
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
  <div v-loading="loading" class="job-page">
    <el-header class="flex justify-between">
      <div class="left-box common-header">
        <h3 class="title">定时任务</h3>
        <p class="desc">管理系统定时调度任务</p>
      </div>
      <div class="right-box flex items-center">
        <el-icon class="reload-btn mr-4 btn" @click="loadData">
          <Refresh />
        </el-icon>
        <el-button type="primary" @click="openAdd">
          <el-icon size="16" class="mr-1">
            <Plus />
          </el-icon>
          新增任务
        </el-button>
      </div>
    </el-header>

    <el-header class="search-header">
      <el-form :inline="true" :model="query" class="search-form">
        <el-form-item label="任务名称">
          <el-input
            v-model="query.jobName"
            clearable
            placeholder="请输入任务名称"
            style="width: 200px"
            @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item label="任务组名">
          <el-input
            v-model="query.jobGroup"
            clearable
            placeholder="请输入任务组名"
            style="width: 200px"
            @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select
            v-model="query.status"
            clearable
            placeholder="全部状态"
            style="width: 140px"
            @change="handleQuery"
          >
            <el-option label="正常" :value="0" />
            <el-option label="停用" :value="1" />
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
          <el-table-column prop="jobName" label="任务名称" min-width="120" />
          <el-table-column prop="jobGroup" label="任务组名" min-width="100" />
          <el-table-column
            prop="invokeTarget"
            label="调用目标字符串"
            min-width="200"
            show-overflow-tooltip
          />
          <el-table-column
            prop="cronExpression"
            label="cron 表达式"
            min-width="140"
          />
          <el-table-column label="状态" width="100" align="center">
            <template #default="{ row }">
              <el-switch
                v-model="row.status"
                :active-value="0"
                :inactive-value="1"
                @change="handleStatusChange(row)"
              />
            </template>
          </el-table-column>
          <el-table-column
            prop="remark"
            label="备注"
            min-width="120"
            show-overflow-tooltip
          />
          <el-table-column prop="createTime" label="创建时间" width="170" />
          <el-table-column
            label="操作"
            width="300"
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
              <el-button link type="primary" @click="onRun(row)"
                >执行一次</el-button
              >
              <el-button link type="primary" @click="onViewLog(row)"
                >日志</el-button
              >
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
      width="720px"
      destroy-on-close
      @closed="resetForm"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="formRules"
        label-width="100px"
      >
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="任务名称" prop="jobName">
              <el-input v-model="form.jobName" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="任务组名" prop="jobGroup">
              <el-select v-model="form.jobGroup" class="w-full">
                <el-option
                  v-for="o in groupOptions"
                  :key="o.value"
                  :label="o.label"
                  :value="o.value"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="调用目标" prop="invokeTarget">
          <el-input
            v-model="form.invokeTarget"
            placeholder="如:ryTask.ryNoParams"
          />
        </el-form-item>
        <el-form-item label="cron 表达式" prop="cronExpression">
          <el-input
            v-model="form.cronExpression"
            placeholder="如:0/10 * * * * ?"
          />
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="错失策略">
              <el-select v-model="form.misfirePolicy" class="w-full">
                <el-option
                  v-for="o in misfireOptions"
                  :key="o.value"
                  :label="o.label"
                  :value="o.value"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="是否并发">
              <el-radio-group v-model="form.concurrent">
                <el-radio-button :label="0">允许</el-radio-button>
                <el-radio-button :label="1">禁止</el-radio-button>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio-button :label="0">正常</el-radio-button>
            <el-radio-button :label="1">停用</el-radio-button>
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
.job-page {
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
