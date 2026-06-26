<script setup lang="ts">
import { nextTick, onMounted, reactive, ref } from "vue";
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
  addRole,
  assignRoleMenus,
  changeRoleStatus,
  deleteRole,
  getRole,
  getRoleMenuIds,
  listRole,
  updateRole,
  updateRoleSort
} from "@/api/system/role";
import { menuTreeSelect } from "@/api/system/menu";
import SortDialog from "@/components/SortDialog/index.vue";
import type {
  SysMenuTreeSelect,
  SysRole,
  SysRoleForm,
  SysRoleQuery
} from "@/api/system/types";

defineOptions({ name: "SystemRole" });

const loading = ref(false);
const submitLoading = ref(false);
const dataList = ref<SysRole[]>([]);
const total = ref(0);
const dialogVisible = ref(false);
const dialogTitle = ref("");
const formRef = ref();
const menuTree = ref<SysMenuTreeSelect[]>([]);

const menuVisible = ref(false);
const menuLoading = ref(false);
const menuTreeRef = ref();
const currentRoleId = ref<number>(0);
const sortDialogRef = ref();

const query = reactive<SysRoleQuery>({
  pageNum: 1,
  pageSize: 10,
  roleName: "",
  roleKey: "",
  status: undefined
});

const form = reactive<SysRoleForm>({
  id: undefined,
  roleName: "",
  roleKey: "",
  sort: 0,
  dataScope: 1,
  status: 0,
  remark: ""
});

const formRules = {
  roleName: [{ required: true, message: "请输入角色名称", trigger: "blur" }],
  roleKey: [{ required: true, message: "请输入角色标识", trigger: "blur" }]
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
    const res = await listRole(query);
    const page = normalizePage<SysRole>(res);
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
  query.roleName = "";
  query.roleKey = "";
  query.status = undefined;
  loadData();
}

function resetForm() {
  form.id = undefined;
  form.roleName = "";
  form.roleKey = "";
  form.sort = 0;
  form.dataScope = 1;
  form.status = 0;
  form.remark = "";
  formRef.value?.clearValidate();
}

async function openAdd() {
  resetForm();
  dialogTitle.value = "新增角色";
  dialogVisible.value = true;
}

type TableRow = SysRole | Record<string, any>;

async function openEdit(row: TableRow) {
  const role = row as SysRole;
  resetForm();
  const detail = await getRole(role.id);
  if (!detail) {
    message("获取角色详情失败", { type: "error" });
    return;
  }
  Object.assign(form, {
    id: detail.id,
    roleName: detail.roleName,
    roleKey: detail.roleKey,
    sort: detail.sort,
    dataScope: detail.dataScope,
    status: detail.status,
    remark: detail.remark
  });
  dialogTitle.value = "编辑角色";
  dialogVisible.value = true;
}

async function loadMenuTree() {
  const res = await menuTreeSelect();
  if (res) {
    menuTree.value = res;
  }
}

async function openMenuAssign(row: TableRow) {
  const role = row as SysRole;
  currentRoleId.value = role.id;
  await loadMenuTree();
  menuVisible.value = true;
  const menuIds = await getRoleMenuIds(role.id);
  nextTick(() => {
    menuTreeRef.value?.setCheckedKeys(menuIds ?? [], false);
  });
}

async function submitMenus() {
  menuLoading.value = true;
  try {
    const checked = menuTreeRef.value?.getCheckedKeys() ?? [];
    const halfChecked = menuTreeRef.value?.getHalfCheckedKeys() ?? [];
    await assignRoleMenus(currentRoleId.value, [...checked, ...halfChecked]);
    message("菜单权限分配成功", { type: "success" });
    menuVisible.value = false;
  } finally {
    menuLoading.value = false;
  }
}

async function submitForm() {
  if (!formRef.value) return;

  await formRef.value.validate(async (valid: boolean) => {
    if (!valid) return;

    submitLoading.value = true;
    try {
      const request = form.id ? updateRole : addRole;
      await request({ ...form });
      message(`${form.id ? "修改" : "新增"}成功`, { type: "success" });
      dialogVisible.value = false;
      loadData();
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
      name: item.roleName
    }))
  );
}

async function handleDelete(row: TableRow) {
  const role = row as SysRole;
  await ElMessageBox.confirm(`确定删除角色「${role.roleName}」吗?`, "提示", {
    type: "warning"
  });
  await deleteRole(String(role.id));
  message("删除成功", { type: "success" });
  loadData();
}

async function handleStatusChange(row: TableRow) {
  const role = row as SysRole;
  try {
    await changeRoleStatus(role.id, role.status);
    message("状态修改成功", { type: "success" });
  } catch (error) {
    role.status = role.status === 0 ? 1 : 0;
    throw error;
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

onMounted(loadData);
</script>

<template>
  <div v-loading="loading" class="role-page">
    <el-header class="flex justify-between">
      <div class="left-box common-header">
        <h3 class="title">角色管理</h3>
        <p class="desc">管理系统角色与菜单权限</p>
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
          新增角色
        </el-button>
      </div>
    </el-header>

    <el-header class="search-header">
      <el-form :inline="true" :model="query" class="search-form">
        <el-form-item label="角色名称">
          <el-input
            v-model="query.roleName"
            clearable
            placeholder="角色名称"
            style="width: 200px"
            @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item label="角色标识">
          <el-input
            v-model="query.roleKey"
            clearable
            placeholder="角色标识"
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
          <el-table-column
            prop="roleName"
            label="角色名称"
            min-width="130"
            show-overflow-tooltip
          />
          <el-table-column
            prop="roleKey"
            label="角色标识"
            min-width="130"
            show-overflow-tooltip
          />
          <el-table-column prop="sort" label="排序" width="80" align="center" />
          <el-table-column label="状态" width="110" align="center">
            <template #default="{ row }">
              <el-switch
                v-model="(row as SysRole).status"
                :active-value="0"
                :inactive-value="1"
                :disabled="(row as SysRole).roleKey === 'admin'"
                active-text="正常"
                inactive-text="停用"
                inline-prompt
                @change="handleStatusChange(row)"
              />
            </template>
          </el-table-column>
          <el-table-column
            prop="createTime"
            label="创建时间"
            min-width="170"
            show-overflow-tooltip
          />
          <el-table-column
            label="操作"
            width="260"
            fixed="right"
            align="center"
          >
            <template #default="{ row }">
              <el-button
                v-if="(row as SysRole).roleKey !== 'admin'"
                link
                type="primary"
                @click="openEdit(row)"
              >
                <el-icon size="15" class="mr-1">
                  <Edit />
                </el-icon>
                编辑
              </el-button>
              <el-button
                v-if="(row as SysRole).roleKey !== 'admin'"
                link
                type="primary"
                @click="openMenuAssign(row)"
              >
                菜单权限
              </el-button>
              <el-button
                v-if="(row as SysRole).roleKey !== 'admin'"
                link
                type="danger"
                @click="handleDelete(row)"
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
            <el-form-item label="角色名称" prop="roleName">
              <el-input v-model="form.roleName" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="角色标识" prop="roleKey">
              <el-input v-model="form.roleKey" :disabled="!!form.id" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="排序">
              <el-input-number v-model="form.sort" :min="0" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态">
              <el-radio-group v-model="form.status">
                <el-radio-button :value="0">正常</el-radio-button>
                <el-radio-button :value="1">停用</el-radio-button>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="备注">
              <el-input
                v-model="form.remark"
                type="textarea"
                :rows="3"
                placeholder="请输入备注"
              />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button type="info" @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="submitForm">
          确定
        </el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="menuVisible"
      title="分配菜单权限"
      width="680px"
      destroy-on-close
    >
      <el-tree
        ref="menuTreeRef"
        :data="menuTree"
        :props="{ children: 'children', label: 'label' }"
        node-key="id"
        show-checkbox
        default-expand-all
        class="border border-gray-200 p-2 max-h-96 overflow-auto"
      />
      <template #footer>
        <el-button type="info" @click="menuVisible = false">取消</el-button>
        <el-button type="primary" :loading="menuLoading" @click="submitMenus">
          确定
        </el-button>
      </template>
    </el-dialog>

    <SortDialog
      ref="sortDialogRef"
      title="调整角色顺序"
      :api-fn="updateRoleSort"
      @success="loadData"
    />
  </div>
</template>

<style scoped lang="scss">
.role-page {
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
