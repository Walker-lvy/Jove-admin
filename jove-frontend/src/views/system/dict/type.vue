<script setup lang="ts">
import { onMounted, ref, reactive } from "vue";
import { message } from "@/utils/message";
import { ElMessageBox } from "element-plus";
import { Delete } from "@element-plus/icons-vue";
import {
  listDict,
  treeDict,
  addDict,
  updateDict,
  deleteDict,
  updateDictSort
} from "@/api/system/dict";
import SortDialog from "@/components/SortDialog/index.vue";
import type { SysDict, SysDictForm, SysDictQuery } from "@/api/system/types";

defineOptions({ name: "SystemDict" });

const loading = ref(false);
const dataList = ref<SysDict[]>([]);
const treeData = ref<SysDict[]>([]);
const selectedDict = ref<SysDict | null>(null);
const total = ref(0);
const treeFilter = ref("");

const query = reactive<SysDictQuery & { pageNum: number; pageSize: number }>({
  pageNum: 1,
  pageSize: 10,
  dictName: "",
  dictType: "",
  parentId: undefined,
  nodeType: undefined,
  status: undefined
});

const statusMap: Record<number, { text: string; tag: string }> = {
  0: { text: "停用", tag: "danger" },
  1: { text: "正常", tag: "success" }
};

const sortDialogRef = ref();

async function loadData() {
  loading.value = true;
  try {
    const res = await listDict(query);
    if (res) {
      dataList.value = res.list;
      total.value = res.total;
    }
  } finally {
    loading.value = false;
  }
}

async function loadTree() {
  const res = await treeDict({
    dictName: query.dictName,
    status: query.status
  });
  if (res) {
    treeData.value = res;
  }
}

function onSearch() {
  query.pageNum = 1;
  loadTree();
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

function onReset() {
  query.dictName = "";
  query.dictType = "";
  query.status = undefined;
  query.parentId = undefined;
  query.nodeType = undefined;
  selectedDict.value = null;
  onSearch();
}

function filterTreeNode(filterText: string, data: SysDict) {
  if (!filterText) return true;
  return (
    data.dictName.includes(filterText) || data.dictType?.includes(filterText)
  );
}

function onTreeNodeClick(data: SysDict) {
  selectedDict.value = data;
  query.parentId = data.nodeType === 1 ? data.id : data.parentId;
  query.nodeType = 2;
  query.dictType = "";
  query.pageNum = 1;
  loadData();
}

const dialogVisible = ref(false);
const dialogMode = ref<"add" | "edit">("add");
const formRef = ref();
const formParentName = ref("");
const form = reactive<SysDictForm>({
  parentId: 0,
  nodeType: 1,
  dictName: "",
  dictType: "",
  dictValue: "",
  cssClass: "",
  listClass: "default",
  sort: 0,
  status: 1,
  isDefault: 0,
  remark: ""
});

const formRules = {
  nodeType: [{ required: true, message: "请选择节点类型", trigger: "change" }],
  dictName: [{ required: true, message: "请输入字典名称", trigger: "blur" }],
  dictType: [
    { required: true, message: "请输入字典类型", trigger: "blur" },
    {
      validator: (_rule: any, value: string, callback: Function) => {
        if (form.nodeType === 1 && !value) {
          callback(new Error("请输入字典类型"));
        } else {
          callback();
        }
      },
      trigger: "blur"
    }
  ],
  dictValue: [
    {
      validator: (_rule: any, value: string, callback: Function) => {
        if (form.nodeType === 2 && !value) {
          callback(new Error("请输入字典键值"));
        } else {
          callback();
        }
      },
      trigger: "blur"
    }
  ]
};

function resetForm() {
  formParentName.value = "";
  Object.assign(form, {
    id: undefined,
    parentId: selectedDict.value?.nodeType === 1 ? selectedDict.value.id : 0,
    nodeType: 1,
    dictName: "",
    dictType: "",
    dictValue: "",
    cssClass: "",
    listClass: "default",
    sort: 0,
    status: 1,
    isDefault: 0,
    remark: ""
  });
  formRef.value?.clearValidate();
}

function openAdd(isType = false, parent?: SysDict) {
  resetForm();
  dialogMode.value = "add";
  const parentNode = parent || selectedDict.value;
  if (!isType && parentNode?.nodeType !== 1) {
    message("请先选择字典类型", { type: "warning" });
    return;
  }
  form.parentId = isType ? 0 : parentNode?.id || 0;
  form.nodeType = isType ? 1 : 2;
  form.dictType = isType ? "" : parentNode?.dictType || "";
  formParentName.value = isType ? "作为字典类型" : parentNode?.dictName || "";
  dialogVisible.value = true;
}

function openEdit(row: SysDict) {
  resetForm();
  dialogMode.value = "edit";
  Object.assign(form, {
    id: row.id,
    parentId: row.parentId,
    nodeType: row.nodeType,
    dictName: row.dictName,
    dictType: row.dictType,
    dictValue: row.dictValue,
    cssClass: row.cssClass,
    listClass: row.listClass || "default",
    sort: row.sort,
    status: row.status,
    isDefault: row.isDefault,
    remark: row.remark
  });
  dialogVisible.value = true;
}

async function submitForm() {
  await formRef.value?.validate(async valid => {
    if (!valid) return;
    const api = dialogMode.value === "add" ? addDict : updateDict;
    const res = await api(form);
    if (res) {
      message(dialogMode.value === "add" ? "新增成功" : "修改成功", {
        type: "success"
      });
      dialogVisible.value = false;
      loadTree();
      loadData();
    }
  });
}

async function onDelete(row: SysDict) {
  if (row.children && row.children.length > 0) {
    ElMessageBox.confirm(
      `分类「${row.dictName}」下还有子字典，删除后将一并删除，确定继续吗?`,
      "提示",
      { type: "warning" }
    )
      .then(async () => {
        await doDelete(row);
      })
      .catch(() => {});
    return;
  }
  await doDelete(row);
}

async function doDelete(row: SysDict) {
  ElMessageBox.confirm(`确定删除「${row.dictName}」吗?`, "提示", {
    type: "warning"
  })
    .then(async () => {
      const res = await deleteDict(String(row.id));
      if (res) {
        message("删除成功", { type: "success" });
        loadTree();
        loadData();
        if (selectedDict.value?.id === row.id) {
          selectedDict.value = null;
          query.dictType = "";
          query.parentId = undefined;
          query.nodeType = undefined;
        }
      }
    })
    .catch(() => {});
}

function openSortDialog() {
  if (dataList.value.length === 0) {
    message("当前没有可排序的数据", { type: "warning" });
    return;
  }
  sortDialogRef.value?.open(
    dataList.value.map(item => ({
      id: item.id,
      sort: item.sort,
      name: item.dictName
    }))
  );
}

onMounted(() => {
  loadTree();
  loadData();
});
</script>

<template>
  <div v-loading="loading" class="dict-type-page">
    <el-header class="flex justify-between">
      <div class="left-box common-header">
        <h3 class="title">字典管理</h3>
        <p class="desc">管理系统字典类型与字典数据</p>
      </div>
      <div class="right-box flex items-center">
        <el-icon class="reload-btn mr-4 btn" @click="loadTree">
          <Refresh />
        </el-icon>
        <el-button type="primary" @click="openAdd(true)">
          <el-icon size="16" class="mr-1">
            <Plus />
          </el-icon>
          新增分类
        </el-button>
        <el-button
          :disabled="!selectedDict || selectedDict.nodeType !== 1"
          @click="openAdd(false)"
        >
          <el-icon size="16" class="mr-1">
            <Plus />
          </el-icon>
          新增字典
        </el-button>
      </div>
    </el-header>

    <el-header class="search-header">
      <el-form :inline="true" :model="query" class="search-form">
        <el-form-item label="字典名称">
          <el-input
            v-model="query.dictName"
            placeholder="字典名称"
            clearable
            style="width: 220px"
            @keyup.enter="onSearch"
          />
        </el-form-item>
        <el-form-item label="字典类型">
          <el-input
            v-model="query.dictType"
            placeholder="字典类型"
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
            <el-option label="正常" :value="1" />
            <el-option label="停用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="onSearch">搜索</el-button>
          <el-button @click="onReset">
            <el-icon size="14" class="mr-1"><RefreshLeft /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-header>

    <el-main>
      <div class="layout">
        <aside class="tree-pane">
          <div class="tree-header">
            <span>字典结构</span>
            <el-button
              link
              type="primary"
              size="small"
              @click="
                selectedDict = null;
                query.dictType = '';
                query.parentId = undefined;
                query.nodeType = undefined;
                loadData();
              "
            >
              查看全部
            </el-button>
          </div>
          <div class="tree-body">
            <el-input
              v-model="treeFilter"
              clearable
              size="small"
              placeholder="筛选字典"
              class="tree-filter"
            />
            <el-tree
              :data="treeData"
              :props="{ label: 'dictName', children: 'children' }"
              node-key="id"
              :filter-node-method="filterTreeNode"
              :default-expand-all="true"
              :expand-on-click-node="false"
              highlight-current
              class="dict-type-tree"
              @node-click="onTreeNodeClick"
            >
              <template #default="{ data }">
                <span class="tree-node">
                  <span class="node-name">{{ data.dictName }}</span>
                  <el-tag
                    v-if="data.nodeType === 1 && data.parentId === 0"
                    size="small"
                    type="warning"
                    effect="plain"
                    class="ml-1"
                  >
                    分类
                  </el-tag>
                  <el-tag
                    v-else-if="data.nodeType === 2"
                    size="small"
                    type="info"
                    effect="plain"
                    class="ml-1"
                  >
                    字典
                  </el-tag>
                </span>
              </template>
            </el-tree>
          </div>
        </aside>

        <main class="table-pane">
          <div class="table-box">
            <el-table v-loading="loading" :data="dataList" border stripe>
              <el-table-column
                prop="dictName"
                label="字典名称"
                min-width="160"
              />
              <el-table-column
                prop="dictValue"
                label="字典键值"
                min-width="120"
              />
              <el-table-column
                prop="cssClass"
                label="字典样式"
                min-width="120"
              />
              <el-table-column label="属性列表" width="120">
                <template #default="{ row }">
                  <el-tag :type="(row.listClass as any) || 'info'">
                    {{ row.listClass || "默认" }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="sort" label="排序" width="80" />
              <el-table-column label="是否默认" width="100">
                <template #default="{ row }">
                  <el-tag :type="row.isDefault ? 'primary' : 'info'">
                    {{ row.isDefault ? "是" : "否" }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="状态" width="100">
                <template #default="{ row }">
                  <el-tag :type="statusMap[row.status]?.tag as any">
                    {{ statusMap[row.status]?.text ?? "-" }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="remark" label="备注" min-width="160" />
              <el-table-column prop="createTime" label="创建时间" width="170" />
              <el-table-column label="操作" width="260" fixed="right">
                <template #default="{ row }">
                  <el-button
                    v-if="row.parentId === 0 && row.nodeType === 1"
                    link
                    type="primary"
                    @click="openAdd(false, row as any)"
                  >
                    新增下级
                  </el-button>
                  <el-button link type="primary" @click="openEdit(row as any)">
                    编辑
                  </el-button>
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
              @size-change="handleSizeChange"
              @current-change="handleCurrentChange"
            />
          </div>
        </main>
      </div>
    </el-main>

    <el-dialog
      v-model="dialogVisible"
      :title="dialogMode === 'add' ? '新增字典' : '编辑字典'"
      width="640px"
      destroy-on-close
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="formRules"
        label-width="100px"
      >
        <el-form-item v-if="dialogMode === 'add'" label="上级分类">
          <el-input :model-value="formParentName" disabled />
        </el-form-item>
        <el-form-item
          v-if="dialogMode === 'add'"
          label="节点类型"
          prop="nodeType"
        >
          <el-radio-group v-model="form.nodeType">
            <el-radio :value="1">字典类型</el-radio>
            <el-radio :value="2">字典数据</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="字典名称" prop="dictName">
          <el-input v-model="form.dictName" />
        </el-form-item>
        <el-form-item
          v-if="form.nodeType === 1"
          label="字典类型"
          prop="dictType"
        >
          <el-input v-model="form.dictType" :disabled="dialogMode === 'edit'" />
        </el-form-item>
        <el-row v-if="form.nodeType === 2" :gutter="16">
          <el-col :span="12">
            <el-form-item label="字典键值" prop="dictValue">
              <el-input v-model="form.dictValue" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="字典样式">
              <el-input v-model="form.cssClass" placeholder="css class" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row v-if="form.nodeType === 2" :gutter="16">
          <el-col :span="12">
            <el-form-item label="属性列表">
              <el-select v-model="form.listClass" class="w-full">
                <el-option label="默认" value="default" />
                <el-option label="主要" value="primary" />
                <el-option label="成功" value="success" />
                <el-option label="警告" value="warning" />
                <el-option label="信息" value="info" />
                <el-option label="危险" value="danger" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="排序">
              <el-input-number v-model="form.sort" :min="0" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">正常</el-radio>
            <el-radio :value="0">停用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>

    <SortDialog
      ref="sortDialogRef"
      title="调整字典顺序"
      :api-fn="updateDictSort"
      @success="loadData"
    />
  </div>
</template>

<style scoped lang="scss">
.dict-type-page {
  height: 100%;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  min-height: 0;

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
    flex: 1;
    min-height: 0;
    padding: 0 16px;
  }

  .layout {
    display: flex;
    height: 100%;
    min-height: 0;
    gap: 16px;
  }

  .tree-pane {
    width: 280px;
    flex-shrink: 0;
    border: 1px solid var(--el-border-color-light);
    border-radius: 4px;
    background: #fff;
    display: flex;
    flex-direction: column;
    overflow: hidden;
  }

  .tree-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 12px 16px;
    border-bottom: 1px solid var(--el-border-color-light);
    font-weight: 500;
  }
  .tree-body {
    flex: 1;
    overflow: auto;
    padding: 8px;
  }
  .tree-filter {
    margin-bottom: 8px;
  }
  .dict-type-tree {
    background: transparent;
  }
  .tree-node {
    display: flex;
    align-items: center;
    gap: 6px;
    width: 100%;
    .node-name {
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }
  }
  .table-pane {
    flex: 1;
    display: flex;
    flex-direction: column;
    min-width: 0;
    min-height: 0;
    overflow: hidden;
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
