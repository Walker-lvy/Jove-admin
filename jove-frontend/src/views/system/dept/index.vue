<script setup lang="ts">
import { onMounted, ref, reactive } from "vue";
import { ElMessageBox } from "element-plus";
import {
  Delete,
  Edit,
  Plus,
  Refresh,
  RefreshLeft,
  Search,
  Rank
} from "@element-plus/icons-vue";
import { message } from "@/utils/message";
import {
  listDept,
  listDeptTree,
  getDept,
  addDept,
  updateDept,
  deleteDept,
  changeDeptStatus,
  updateDeptSort
} from "@/api/system/dept";
import { listUser } from "@/api/system/user";
import type { SysUser } from "@/api/system/types";
import SortDialog from "@/components/SortDialog/index.vue";
import type { SysDept, SysDeptForm, SysDeptQuery } from "@/api/system/types";

defineOptions({ name: "SystemDept" });

const loading = ref(false);
const submitLoading = ref(false);
const dataList = ref<SysDept[]>([]);
const query = reactive<SysDeptQuery>({
  deptName: "",
  status: undefined
});

const deptTree = ref<SysDept[]>([]);

const tableRef = ref();
const sortDialogRef = ref();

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
    const res = await listDept(query);
    const page = normalizePage<SysDept>(res);
    dataList.value = page.list;
  } finally {
    loading.value = false;
  }
}

async function loadTree() {
  const res = await listDeptTree();
  if (res) {
    deptTree.value = res;
  }
}

function onSearch() {
  loadData();
}

function onReset() {
  query.deptName = "";
  query.status = undefined;
  loadData();
}

/* ========== 表单弹窗 ========== */
const dialogVisible = ref(false);
const dialogMode = ref<"add" | "edit">("add");
const formRef = ref();
const form = reactive<SysDeptForm>({
  parentId: 0,
  deptName: "",
  sort: 0,
  leader: "",
  leaderId: undefined,
  phone: "",
  email: "",
  status: 0
});

const formRules = {
  deptName: [{ required: true, message: "请输入部门名称", trigger: "blur" }],
  sort: [{ required: true, message: "请输入排序", trigger: "blur" }]
};

/* ========== 负责人选择 ========== */
const leaderOptions = ref<SysUser[]>([]);
const leaderLoading = ref(false);

async function searchLeader(query: string) {
  leaderLoading.value = true;
  try {
    const res = await listUser({
      pageNum: 1,
      pageSize: 50,
      keyword: query
    } as any);
    leaderOptions.value = (res as any).list || (res as any) || [];
  } finally {
    leaderLoading.value = false;
  }
}

function onLeaderChange(userId: number) {
  const user = leaderOptions.value.find(u => u.id === userId);
  if (user) {
    form.leader = user.nickname || user.username;
    form.leaderId = user.id;
  }
}

function onLeaderClear() {
  form.leader = "";
  form.leaderId = undefined;
}

function resetForm() {
  Object.assign(form, {
    id: undefined,
    parentId: 0,
    deptName: "",
    sort: 0,
    leader: "",
    leaderId: undefined,
    phone: "",
    email: "",
    status: 0
  });
  formRef.value?.clearValidate();
}

function openAdd() {
  resetForm();
  dialogMode.value = "add";
  dialogVisible.value = true;
}

type TableRow = SysDept | Record<string, any>;

async function openEdit(row: TableRow) {
  const dept = row as SysDept;
  resetForm();
  dialogMode.value = "edit";
  const res = await getDept(dept.id);
  if (res) {
    Object.assign(form, res);
    if (form.leaderId) {
      await searchLeader(form.leader);
    }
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
      const api = dialogMode.value === "add" ? addDept : updateDept;
      await api(form);
      message(dialogMode.value === "add" ? "新增成功" : "修改成功", {
        type: "success"
      });
      dialogVisible.value = false;
      loadData();
      loadTree();
    } catch {
      message("操作失败", { type: "error" });
    } finally {
      submitLoading.value = false;
    }
  });
}

function openSortDialog() {
  sortDialogRef.value?.open(
    dataList.value.map(item => ({
      id: item.id,
      sort: item.sort,
      name: item.deptName
    }))
  );
}

function onDelete(row: TableRow) {
  const dept = row as SysDept;
  ElMessageBox.confirm(`确定删除部门「${dept.deptName}」吗?`, "提示", {
    type: "warning"
  })
    .then(async () => {
      const res = await deleteDept(dept.id);
      if (res) {
        message("删除成功", { type: "success" });
        loadData();
        loadTree();
      }
    })
    .catch(() => {});
}

async function onStatusChange(row: TableRow) {
  const dept = row as SysDept;
  try {
    await changeDeptStatus(dept.id, dept.status);
    message("状态修改成功", { type: "success" });
  } catch {
    dept.status = dept.status === 0 ? 1 : 0;
  }
}

onMounted(() => {
  loadData();
  loadTree();
});
</script>

<template>
  <div v-loading="loading" class="dept-page">
    <el-header class="flex justify-between">
      <div class="left-box common-header">
        <h3 class="title">部门管理</h3>
        <p class="desc">管理系统组织架构与部门层级</p>
      </div>
      <div class="right-box flex items-center">
        <el-icon class="reload-btn mr-4 btn" @click="loadData">
          <Refresh />
        </el-icon>
        <el-button @click="openSortDialog">
          <el-icon size="15" class="mr-1"><Rank /></el-icon>
          调整顺序
        </el-button>
        <el-button type="primary" @click="openAdd">
          <el-icon size="16" class="mr-1">
            <Plus />
          </el-icon>
          新增部门
        </el-button>
      </div>
    </el-header>

    <el-header class="search-header">
      <el-form :inline="true" :model="query" class="search-form">
        <el-form-item label="部门名称">
          <el-input
            v-model="query.deptName"
            placeholder="部门名称"
            clearable
            style="width: 220px"
            @keyup.enter="onSearch"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select
            v-model="query.status"
            clearable
            placeholder="全部"
            style="width: 140px"
            @change="onSearch"
          >
            <el-option label="正常" :value="0" />
            <el-option label="停用" :value="1" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="onSearch">
            <el-icon size="16" class="mr-1">
              <Search />
            </el-icon>
            查询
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
        <el-table
          ref="tableRef"
          :data="dataList"
          row-key="id"
          :tree-props="{ children: 'children' }"
          default-expand-all
          border
        >
          <el-table-column prop="deptName" label="部门名称" min-width="180" />
          <el-table-column
            prop="leader"
            label="负责人"
            width="120"
            show-overflow-tooltip
          />
          <el-table-column
            prop="phone"
            label="联系电话"
            width="140"
            show-overflow-tooltip
          />
          <el-table-column
            prop="email"
            label="邮箱"
            min-width="180"
            show-overflow-tooltip
          />
          <el-table-column prop="sort" label="排序" align="center" width="80" />
          <el-table-column
            prop="createTime"
            label="创建时间"
            min-width="170"
            show-overflow-tooltip
          />
          <el-table-column label="状态" align="center" width="100">
            <template #default="{ row }">
              <el-switch
                v-model="row.status"
                :active-value="0"
                :inactive-value="1"
                @change="onStatusChange(row)"
              />
            </template>
          </el-table-column>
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
              <el-button link type="danger" @click="onDelete(row)">
                <el-icon size="15" class="mr-1">
                  <Delete />
                </el-icon>
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-main>

    <el-dialog
      v-model="dialogVisible"
      :title="dialogMode === 'add' ? '新增部门' : '编辑部门'"
      width="640px"
      destroy-on-close
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="formRules"
        label-width="100px"
      >
        <el-form-item label="上级部门">
          <el-tree-select
            v-model="form.parentId"
            :data="deptTree"
            :props="{ label: 'deptName' }"
            check-strictly
            node-key="id"
            clearable
            placeholder="顶级"
            style="width: 100%"
          />
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="部门名称" prop="deptName">
              <el-input v-model="form.deptName" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="显示排序" prop="sort">
              <el-input-number
                v-model="form.sort"
                :min="0"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="负责人">
              <el-select
                v-model="form.leaderId"
                filterable
                remote
                reserve-keyword
                placeholder="搜索用户名"
                :remote-method="searchLeader"
                :loading="leaderLoading"
                clearable
                value-key="id"
                style="width: 100%"
                @change="onLeaderChange"
                @clear="onLeaderClear"
              >
                <el-option
                  v-for="u in leaderOptions"
                  :key="u.id"
                  :label="u.nickname || u.username"
                  :value="u.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话">
              <el-input v-model="form.phone" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="邮箱">
          <el-input v-model="form.email" />
        </el-form-item>
        <el-form-item label="部门状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="0">正常</el-radio>
            <el-radio :value="1">停用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button type="info" @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>

    <SortDialog
      ref="sortDialogRef"
      title="调整部门顺序"
      :api-fn="updateDeptSort"
      @success="loadData"
    />
  </div>
</template>

<style scoped lang="scss">
.dept-page {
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

  :deep(.el-dialog .el-radio-group) {
    width: 100%;

    .el-radio-button {
      flex: 1;
    }
  }
}
</style>
