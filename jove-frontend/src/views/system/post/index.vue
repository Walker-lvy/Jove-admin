<script setup lang="ts">
import { onMounted, reactive, ref } from "vue";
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
  listPost,
  getPost,
  addPost,
  updatePost,
  deletePost,
  changePostStatus,
  updatePostSort
} from "@/api/system/post";
import SortDialog from "@/components/SortDialog/index.vue";
import type { SysPost, SysPostForm, PageQuery } from "@/api/system/types";
import {
  COMMON_STATUS_DISABLED,
  COMMON_STATUS_NORMAL,
  toggleCommonStatus
} from "@/utils/status";

defineOptions({ name: "SystemPost" });

const loading = ref(false);
const dataList = ref<SysPost[]>([]);
const total = ref(0);
const selectedIds = ref<number[]>([]);
const dialogVisible = ref(false);
const dialogMode = ref<"add" | "edit">("add");
const formRef = ref();
const sortDialogRef = ref();

const query = reactive<
  PageQuery & { postCode?: string; postName?: string; status?: number }
>({
  pageNum: 1,
  pageSize: 10,
  postCode: "",
  postName: "",
  status: undefined
});

const form = reactive<SysPostForm>({
  postCode: "",
  postName: "",
  sort: 0,
  status: COMMON_STATUS_NORMAL,
  remark: ""
});

const formRules = {
  postCode: [{ required: true, message: "请输入岗位编码", trigger: "blur" }],
  postName: [{ required: true, message: "请输入岗位名称", trigger: "blur" }],
  sort: [{ required: true, message: "请输入排序", trigger: "blur" }]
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
    const res = await listPost(query);
    const page = normalizePage<SysPost>(res);
    dataList.value = page.list;
    total.value = page.total;
  } finally {
    loading.value = false;
  }
}

function onSearch() {
  query.pageNum = 1;
  loadData();
}

function onReset() {
  query.pageNum = 1;
  query.pageSize = 10;
  query.postCode = "";
  query.postName = "";
  query.status = undefined;
  loadData();
}

type TableRow = SysPost | Record<string, any>;

function resetForm() {
  Object.assign(form, {
    id: undefined,
    postCode: "",
    postName: "",
    sort: 0,
    status: COMMON_STATUS_NORMAL,
    remark: ""
  });
  formRef.value?.clearValidate();
}

function openAdd() {
  resetForm();
  dialogMode.value = "add";
  dialogVisible.value = true;
}

async function openEdit(row: TableRow) {
  resetForm();
  dialogMode.value = "edit";
  const res = await getPost((row as SysPost).id);
  if (res) {
    Object.assign(form, res);
    dialogVisible.value = true;
  } else {
    message((res as any).msg || "操作失败", { type: "error" });
  }
}

async function submitForm() {
  if (!formRef.value) return;
  await formRef.value.validate(async (valid: boolean) => {
    if (!valid) return;
    const api = dialogMode.value === "add" ? addPost : updatePost;
    const res = await api(form);
    if (res) {
      message(dialogMode.value === "add" ? "新增成功" : "修改成功", {
        type: "success"
      });
      dialogVisible.value = false;
      loadData();
    }
  });
}

function openSortDialog() {
  sortDialogRef.value?.open(
    dataList.value.map(item => ({
      id: item.id,
      sort: item.sort,
      name: item.postName
    }))
  );
}

async function onDelete(row?: TableRow) {
  const ids = row ? [(row as SysPost).id] : selectedIds.value;
  if (!ids.length) {
    message("请选择要删除的岗位", { type: "warning" });
    return;
  }
  await ElMessageBox.confirm(`确定删除选中的 ${ids.length} 个岗位吗?`, "提示", {
    type: "warning"
  });
  const res = await deletePost(ids.join(","));
  if (res) {
    message("删除成功", { type: "success" });
    loadData();
  }
}

async function onStatusChange(row: TableRow) {
  const post = row as SysPost;
  try {
    await changePostStatus(post.id, post.status);
    message("状态修改成功", { type: "success" });
  } catch {
    post.status = toggleCommonStatus(post.status);
  }
}

function selectionChange(selection: SysPost[]) {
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

onMounted(loadData);
</script>

<template>
  <div v-loading="loading" class="post-page">
    <el-header class="flex justify-between">
      <div class="left-box common-header">
        <h3 class="title">岗位管理</h3>
        <p class="desc">管理系统岗位信息与编码</p>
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
          新增岗位
        </el-button>
      </div>
    </el-header>

    <el-header class="search-header">
      <el-form :inline="true" :model="query" class="search-form">
        <el-form-item label="岗位编码">
          <el-input
            v-model="query.postCode"
            clearable
            placeholder="岗位编码"
            style="width: 180px"
            @keyup.enter="onSearch"
          />
        </el-form-item>
        <el-form-item label="岗位名称">
          <el-input
            v-model="query.postName"
            clearable
            placeholder="岗位名称"
            style="width: 180px"
            @keyup.enter="onSearch"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select
            v-model="query.status"
            clearable
            placeholder="全部状态"
            style="width: 140px"
            @change="onSearch"
          >
            <el-option label="正常" :value="COMMON_STATUS_NORMAL" />
            <el-option label="停用" :value="COMMON_STATUS_DISABLED" />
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
          <el-button
            type="danger"
            plain
            :disabled="!selectedIds.length"
            @click="onDelete()"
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
          <el-table-column prop="postCode" label="岗位编码" min-width="120" />
          <el-table-column prop="postName" label="岗位名称" min-width="160" />
          <el-table-column prop="sort" label="排序" align="center" width="80" />
          <el-table-column label="状态" align="center" width="110">
            <template #default="{ row }">
              <el-switch
                v-model="row.status"
                :active-value="COMMON_STATUS_NORMAL"
                :inactive-value="COMMON_STATUS_DISABLED"
                active-text="正常"
                inactive-text="停用"
                inline-prompt
                @change="onStatusChange(row)"
              />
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
      :title="dialogMode === 'add' ? '新增岗位' : '编辑岗位'"
      width="560px"
      destroy-on-close
      @closed="resetForm"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="formRules"
        label-width="100px"
      >
        <el-form-item label="岗位编码" prop="postCode">
          <el-input v-model="form.postCode" :disabled="dialogMode === 'edit'" />
        </el-form-item>
        <el-form-item label="岗位名称" prop="postName">
          <el-input v-model="form.postName" />
        </el-form-item>
        <el-form-item label="显示排序" prop="sort">
          <el-input-number v-model="form.sort" :min="0" />
        </el-form-item>
        <el-form-item label="岗位状态">
          <el-radio-group v-model="form.status">
            <el-radio-button :label="COMMON_STATUS_NORMAL"
              >正常</el-radio-button
            >
            <el-radio-button :label="COMMON_STATUS_DISABLED"
              >停用</el-radio-button
            >
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button type="info" @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>

    <SortDialog
      ref="sortDialogRef"
      title="调整岗位顺序"
      :api-fn="updatePostSort"
      @success="loadData"
    />
  </div>
</template>

<style scoped lang="scss">
.post-page {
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
