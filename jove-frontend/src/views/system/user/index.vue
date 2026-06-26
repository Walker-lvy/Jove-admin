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
  addUser,
  changeUserStatus,
  deleteUser,
  getUser,
  listUser,
  resetUserPwd,
  updateUser
} from "@/api/system/user";
import { listDept } from "@/api/system/dept";
import { listRole } from "@/api/system/role";
import { listPost } from "@/api/system/post";
import type {
  SysDept,
  SysPost,
  SysRole,
  SysUser,
  SysUserForm,
  SysUserQuery
} from "@/api/system/types";
import {
  COMMON_STATUS_DISABLED,
  COMMON_STATUS_NORMAL,
  toggleCommonStatus
} from "@/utils/status";

defineOptions({
  name: "SystemUser"
});

const loading = ref(false);
const submitLoading = ref(false);
const dataList = ref<SysUser[]>([]);
const total = ref(0);
const selectedIds = ref<number[]>([]);
const deptOptions = ref<SysDept[]>([]);
const roleOptions = ref<SysRole[]>([]);
const postOptions = ref<SysPost[]>([]);
const dialogVisible = ref(false);
const dialogTitle = ref("");
const formRef = ref();

const query = reactive<SysUserQuery>({
  pageNum: 1,
  pageSize: 10,
  deptId: undefined,
  status: undefined,
  keyword: ""
});

const form = reactive<SysUserForm>({
  deptId: undefined as unknown as number,
  username: "",
  password: "",
  nickname: "",
  email: "",
  phone: "",
  gender: 0,
  status: COMMON_STATUS_NORMAL,
  remark: "",
  roleIds: [],
  postIds: []
});

const formRules = {
  username: [{ required: true, message: "请输入用户账号", trigger: "blur" }],
  password: [
    {
      required: true,
      message: "请输入登录密码",
      trigger: "blur",
      validator: (_rule: any, value: string, callback: any) => {
        if (!form.id && !value) {
          callback(new Error("请输入登录密码"));
        } else {
          callback();
        }
      }
    }
  ],
  nickname: [{ required: true, message: "请输入用户昵称", trigger: "blur" }],
  deptId: [{ required: true, message: "请选择所属部门", trigger: "change" }]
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
    const res = await listUser(query);
    const page = normalizePage<SysUser>(res);
    dataList.value = page.list;
    total.value = page.total;
  } finally {
    loading.value = false;
  }
}

async function loadOptions() {
  const [deptRes, roleRes, postRes] = await Promise.all([
    listDept(),
    listRole({ pageNum: 1, pageSize: 999 }),
    listPost({ pageNum: 1, pageSize: 999 })
  ]);
  deptOptions.value = normalizePage<SysDept>(deptRes).list;
  roleOptions.value = normalizePage<SysRole>(roleRes).list;
  postOptions.value = normalizePage<SysPost>(postRes).list;
}

function handleQuery() {
  query.pageNum = 1;
  loadData();
}

function resetQuery() {
  query.pageNum = 1;
  query.pageSize = 10;
  query.deptId = undefined;
  query.status = undefined;
  query.keyword = "";
  loadData();
}

function resetForm() {
  form.id = undefined;
  form.deptId = undefined as unknown as number;
  form.username = "";
  form.password = "";
  form.nickname = "";
  form.email = "";
  form.phone = "";
  form.gender = 0;
  form.status = COMMON_STATUS_NORMAL;
  form.remark = "";
  form.roleIds = [];
  form.postIds = [];
  formRef.value?.clearValidate();
}

function openAdd() {
  resetForm();
  dialogTitle.value = "新增用户";
  dialogVisible.value = true;
}

type TableRow = SysUser | Record<string, any>;

async function openEdit(row: TableRow) {
  const user = row as SysUser;
  resetForm();
  try {
    const res = await getUser(user.id);
    Object.assign(form, {
      id: res.user.id,
      deptId: res.user.deptId,
      username: res.user.username,
      password: undefined,
      nickname: res.user.nickname,
      email: res.user.email,
      phone: res.user.phone,
      gender: res.user.gender,
      status: res.user.status,
      remark: res.user.remark,
      roleIds: (res.roles ?? []).map(item => item.id),
      postIds: (res.posts ?? []).map(item => item.id)
    });
    roleOptions.value = res.allRoles as SysRole[];
    postOptions.value = res.allPosts as SysPost[];
    dialogTitle.value = "编辑用户";
    dialogVisible.value = true;
  } catch (error) {
    // getUser error already shown by http interceptor
    console.error("[openEdit] failed", error);
  }
}

async function submitForm() {
  if (!formRef.value) return;

  await formRef.value.validate(async (valid: boolean) => {
    if (!valid) return;

    submitLoading.value = true;
    try {
      const request = form.id ? updateUser : addUser;
      await request({ ...form });
      message(`${form.id ? "修改" : "新增"}成功`, { type: "success" });
      dialogVisible.value = false;
      loadData();
    } finally {
      submitLoading.value = false;
    }
  });
}

async function handleDelete(row?: TableRow) {
  const ids = row ? [(row as SysUser).id] : selectedIds.value;
  if (!ids.length) {
    message("请选择要删除的用户", { type: "warning" });
    return;
  }

  await ElMessageBox.confirm(
    `确定删除选中的 ${ids.length} 个用户吗？`,
    "提示",
    {
      type: "warning"
    }
  );
  await deleteUser(ids.join(","));
  message("删除成功", { type: "success" });
  loadData();
}

async function handleResetPwd(row: TableRow) {
  const user = row as SysUser;
  const { value } = await ElMessageBox.prompt(
    `请输入「${user.username}」的新密码`,
    "重置密码",
    {
      inputPattern: /^.{6,}$/,
      inputErrorMessage: "密码长度不能少于 6 位",
      inputValue: "123456"
    }
  );
  await resetUserPwd(user.id, value);
  message("密码重置成功", { type: "success" });
}

async function handleStatusChange(row: TableRow) {
  const user = row as SysUser;
  try {
    await changeUserStatus(user.id, user.status);
    message("状态更新成功", { type: "success" });
  } catch (error) {
    user.status = toggleCommonStatus(user.status);
    throw error;
  }
}

function selectionChange(selection: SysUser[]) {
  selectedIds.value = selection.map(item => item.id);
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
  loadOptions();
  loadData();
});
</script>

<template>
  <div v-loading="loading" class="user-page">
    <el-header class="flex justify-between">
      <div class="left-box common-header">
        <h3 class="title">用户管理</h3>
        <p class="desc">管理系统用户账号、部门、角色与岗位</p>
      </div>
      <div class="right-box flex items-center">
        <el-icon class="reload-btn mr-4 btn" @click="loadData">
          <Refresh />
        </el-icon>
        <el-button type="primary" @click="openAdd">
          <el-icon size="16" class="mr-1">
            <Plus />
          </el-icon>
          新增用户
        </el-button>
      </div>
    </el-header>

    <el-header class="search-header">
      <el-form :inline="true" :model="query" class="search-form">
        <el-form-item label="关键词">
          <el-input
            v-model="query.keyword"
            clearable
            placeholder="账号 / 昵称 / 手机号"
            style="width: 220px"
            @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item label="部门">
          <el-tree-select
            v-model="query.deptId"
            :data="deptOptions"
            clearable
            check-strictly
            node-key="id"
            placeholder="全部部门"
            :props="{ label: 'deptName' }"
            style="width: 220px"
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
            <el-option label="正常" :value="COMMON_STATUS_NORMAL" />
            <el-option label="停用" :value="COMMON_STATUS_DISABLED" />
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
          <el-button
            type="danger"
            plain
            :disabled="!selectedIds.length"
            @click="handleDelete()"
          >
            <el-icon size="16" class="mr-1">
              <Delete />
            </el-icon>
            批量删除
          </el-button>
        </el-form-item>
      </el-form>
    </el-header>

    <el-main>
      <div class="table-box">
        <el-table
          :data="dataList"
          border
          height="100%"
          @selection-change="selectionChange"
        >
          <el-table-column type="selection" width="45" align="center" />
          <el-table-column
            prop="username"
            label="用户账号"
            min-width="130"
            show-overflow-tooltip
          />
          <el-table-column
            prop="nickname"
            label="用户昵称"
            min-width="130"
            show-overflow-tooltip
          />
          <el-table-column
            prop="deptName"
            label="所属部门"
            min-width="130"
            show-overflow-tooltip
          />
          <el-table-column
            prop="phone"
            label="手机号"
            min-width="130"
            show-overflow-tooltip
          />
          <el-table-column
            prop="email"
            label="邮箱"
            min-width="180"
            show-overflow-tooltip
          />
          <el-table-column label="性别" width="82" align="center">
            <template #default="{ row }">
              {{ row.gender === 1 ? "男" : row.gender === 2 ? "女" : "未知" }}
            </template>
          </el-table-column>
          <el-table-column label="状态" width="110" align="center">
            <template #default="{ row }">
              <el-switch
                v-model="row.status"
                :active-value="COMMON_STATUS_NORMAL"
                :inactive-value="COMMON_STATUS_DISABLED"
                :disabled="row.username === 'admin'"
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
            width="230"
            fixed="right"
            align="center"
          >
            <template #default="{ row }">
              <el-button
                v-if="row.username !== 'admin'"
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
                v-if="row.username !== 'admin'"
                link
                type="primary"
                @click="handleResetPwd(row)"
              >
                重置密码
              </el-button>
              <el-button
                v-if="row.username !== 'admin'"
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
        label-width="90px"
      >
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="用户账号" prop="username">
              <el-input v-model="form.username" :disabled="!!form.id" />
            </el-form-item>
          </el-col>
          <el-col v-if="!form.id" :span="12">
            <el-form-item label="登录密码" prop="password">
              <el-input v-model="form.password" show-password />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="用户昵称" prop="nickname">
              <el-input v-model="form.nickname" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="所属部门" prop="deptId">
              <el-tree-select
                v-model="form.deptId"
                :data="deptOptions"
                check-strictly
                node-key="id"
                placeholder="请选择所属部门"
                :props="{ label: 'deptName' }"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="手机号">
              <el-input v-model="form.phone" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="邮箱">
              <el-input v-model="form.email" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="性别">
              <el-radio-group v-model="form.gender">
                <el-radio-button :label="0">未知</el-radio-button>
                <el-radio-button :label="1">男</el-radio-button>
                <el-radio-button :label="2">女</el-radio-button>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态">
              <el-radio-group v-model="form.status">
                <el-radio-button :label="COMMON_STATUS_NORMAL"
                  >正常</el-radio-button
                >
                <el-radio-button :label="COMMON_STATUS_DISABLED"
                  >停用</el-radio-button
                >
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="角色">
              <el-select
                v-model="form.roleIds"
                multiple
                collapse-tags
                collapse-tags-tooltip
                placeholder="请选择角色"
                style="width: 100%"
              >
                <el-option
                  v-for="role in roleOptions"
                  :key="role.id"
                  :label="role.roleName"
                  :value="role.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="岗位">
              <el-select
                v-model="form.postIds"
                multiple
                collapse-tags
                collapse-tags-tooltip
                placeholder="请选择岗位"
                style="width: 100%"
              >
                <el-option
                  v-for="post in postOptions"
                  :key="post.id"
                  :label="post.postName"
                  :value="post.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="备注">
              <el-input
                v-model="form.remark"
                :rows="3"
                type="textarea"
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
  </div>
</template>

<style scoped lang="scss">
.user-page {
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
