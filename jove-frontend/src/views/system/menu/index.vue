<script setup lang="ts">
import { computed, onMounted, reactive, ref, watch } from "vue";
import { ElMessageBox } from "element-plus";
import {
  Delete,
  Edit,
  Plus,
  Refresh,
  RefreshLeft,
  Search,
  Rank,
  CopyDocument
} from "@element-plus/icons-vue";
import { message } from "@/utils/message";
import {
  addMenu,
  changeMenuStatus,
  deleteMenu,
  getMenu,
  listMenu,
  listMenuTree,
  menuTreeSelect,
  updateMenu,
  treeSortMenu
} from "@/api/system/menu";
import MenuSortDialog from "@/components/MenuSortDialog/index.vue";
import type {
  SysMenu,
  SysMenuForm,
  SysMenuQuery,
  SysMenuTreeSelect
} from "@/api/system/types";

defineOptions({
  name: "SystemMenu"
});

const loading = ref(false);
const submitLoading = ref(false);
const dataList = ref<SysMenu[]>([]);
const total = ref(0);
const selectedIds = ref<number[]>([]);
const menuTree = ref<SysMenu[]>([]);
const treeOptions = ref<SysMenuTreeSelect[]>([]);
const dialogVisible = ref(false);
const dialogTitle = ref("");
const formRef = ref();
const menuTreeRef = ref();
const sortDialogRef = ref();

// 当前选中的菜单节点（null = 顶级）
const selectedNode = ref<SysMenu | null>(null);
const selectedAll = ref(true);

// 树节点筛选
const treeFilter = ref("");

function filterNode(value: string, data: SysMenu) {
  if (!value) return true;
  return data.menuName?.includes(value);
}

watch(treeFilter, val => {
  menuTreeRef.value?.filter(val);
});

const query = reactive<SysMenuQuery>({
  pageNum: 1,
  pageSize: 10,
  menuName: "",
  status: undefined,
  parentId: undefined
});

const form = reactive<SysMenuForm>({
  id: undefined,
  parentId: 0,
  menuName: "",
  menuType: "M",
  path: "",
  component: "",
  permission: "",
  icon: "",
  sort: 0,
  visible: 0,
  status: 0,
  isFrame: 0,
  isCache: 0,
  queryParam: ""
});

const formRules = {
  menuName: [{ required: true, message: "请输入菜单名称", trigger: "blur" }],
  sort: [{ required: true, message: "请输入排序", trigger: "blur" }]
};

const menuTypeMap: Record<string, string> = {
  M: "目录",
  C: "菜单",
  F: "按钮"
};

// 标题区显示的"父节点"标签
const parentLabel = computed(() => {
  if (selectedAll.value) return "全部";
  if (!selectedNode.value) return "顶级菜单";
  const type = menuTypeMap[selectedNode.value.menuType] || "";
  return `${selectedNode.value.menuName}（${type}）`;
});

async function loadData() {
  loading.value = true;
  try {
    const res = await listMenu(query);
    dataList.value = res.list ?? [];
    total.value = res.total ?? 0;
  } finally {
    loading.value = false;
  }
}

async function loadTree() {
  const res = await listMenuTree();
  if (Array.isArray(res)) {
    menuTree.value = res as SysMenu[];
  }
}

async function loadOptions() {
  const res = await menuTreeSelect();
  if (Array.isArray(res)) {
    treeOptions.value = res as SysMenuTreeSelect[];
  }
}

function handleQuery() {
  query.pageNum = 1;
  loadData();
}

function resetQuery() {
  query.pageNum = 1;
  query.pageSize = 10;
  query.menuName = "";
  query.status = undefined;
  query.parentId = undefined;
  selectedNode.value = null;
  selectedAll.value = true;
  // 清空树的高亮
  menuTreeRef.value?.setCurrentKey(null);
  loadData();
}

function resetForm() {
  Object.assign(form, {
    id: undefined,
    parentId: 0,
    menuName: "",
    menuType: "M",
    path: "",
    component: "",
    permission: "",
    icon: "",
    sort: 0,
    visible: 0,
    status: 0,
    isFrame: 0,
    isCache: 0,
    queryParam: ""
  });
  formRef.value?.clearValidate();
}

function openAdd() {
  resetForm();
  // 默认在当前选中的节点下新增
  form.parentId = selectedNode.value?.id ?? 0;
  dialogTitle.value = selectedNode.value
    ? `新增子菜单 (上级: ${selectedNode.value.menuName})`
    : "新增菜单";
  dialogVisible.value = true;
}

type TableRow = SysMenu | Record<string, any>;

async function openEdit(row: TableRow) {
  const row_ = row as SysMenu;
  resetForm();
  const res = (await getMenu(row_.id)) as unknown as SysMenu;
  if (res) {
    Object.assign(form, res);
    dialogTitle.value = "编辑菜单";
    dialogVisible.value = true;
  } else {
    message("获取菜单详情失败", { type: "error" });
  }
}

function copyMenu(row: TableRow) {
  const source = row as SysMenu;
  resetForm();
  Object.assign(form, {
    ...source,
    id: undefined
  });
  dialogTitle.value = "复制菜单";
  dialogVisible.value = true;
}

async function submitForm() {
  if (!formRef.value) return;
  await formRef.value.validate(async (valid: boolean) => {
    if (!valid) return;
    submitLoading.value = true;
    try {
      const api = form.id ? updateMenu : addMenu;
      await api(form);
      message(`${form.id ? "修改" : "新增"}成功`, { type: "success" });
      dialogVisible.value = false;
      loadData();
      loadTree();
      loadOptions();
    } finally {
      submitLoading.value = false;
    }
  });
}

function openSortDialog() {
  sortDialogRef.value?.open();
}

async function handleDelete(row?: TableRow) {
  const ids = row ? [(row as SysMenu).id] : selectedIds.value;
  if (!ids.length) {
    message("请选择要删除的菜单", { type: "warning" });
    return;
  }
  await ElMessageBox.confirm(`确定删除选中的 ${ids.length} 个菜单吗?`, "提示", {
    type: "warning"
  });
  for (const id of ids) {
    await deleteMenu(id);
  }
  message("删除成功", { type: "success" });
  loadData();
  loadTree();
  loadOptions();
}

function addChild(row: TableRow) {
  resetForm();
  const parent = row as SysMenu;
  form.parentId = parent.id;
  dialogTitle.value = `新增子菜单 (上级: ${parent.menuName})`;
  dialogVisible.value = true;
}

async function handleStatusChange(row: TableRow) {
  const menu = row as SysMenu;
  try {
    await changeMenuStatus(menu.id, menu.status);
    message("状态修改成功", { type: "success" });
    loadTree();
  } catch {
    menu.status = menu.status === 0 ? 1 : 0;
  }
}

function selectionChange(selection: SysMenu[]) {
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

function onAllClick() {
  selectedAll.value = true;
  selectedNode.value = null;
  query.parentId = undefined;
  query.pageNum = 1;
  menuTreeRef.value?.setCurrentKey(null);
  loadData();
}

function onTreeClick(data: SysMenu) {
  selectedAll.value = false;
  selectedNode.value = data;
  query.parentId = data.id;
  query.pageNum = 1;
  loadData();
}

function onTreeClear() {
  selectedAll.value = true;
  selectedNode.value = null;
  query.parentId = undefined;
  query.pageNum = 1;
  menuTreeRef.value?.setCurrentKey(null);
  loadData();
}

onMounted(() => {
  loadTree();
  loadOptions();
  loadData();
});
</script>

<template>
  <div v-loading="loading" class="menu-page">
    <el-header class="flex justify-between">
      <div class="left-box common-header">
        <h3 class="title">菜单管理</h3>
        <p class="desc">管理系统目录、菜单与按钮,配置路由与权限标识</p>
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
          {{
            selectedNode
              ? `新增子菜单 (上级: ${selectedNode.menuName})`
              : "新增菜单"
          }}
        </el-button>
      </div>
    </el-header>

    <el-header class="search-header">
      <el-form :inline="true" :model="query" class="search-form">
        <el-form-item label="菜单名称">
          <el-input
            v-model="query.menuName"
            clearable
            placeholder="菜单名称"
            style="width: 220px"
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
            <el-option label="显示" :value="0" />
            <el-option label="隐藏" :value="1" />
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

    <div class="layout">
      <!-- 左侧菜单树 -->
      <aside class="tree-pane">
        <div class="tree-header">
          <span>菜单结构</span>
          <el-button link type="primary" size="small" @click="onTreeClear">
            查看顶级
          </el-button>
        </div>
        <div class="tree-body">
          <el-input
            v-model="treeFilter"
            clearable
            size="small"
            placeholder="筛选菜单"
            class="tree-filter"
          />
          <div
            class="tree-all"
            :class="{ 'is-active': selectedAll }"
            @click="onAllClick"
          >
            全部
          </div>
          <el-tree
            ref="menuTreeRef"
            :data="menuTree"
            :props="{ label: 'menuName', children: 'children' }"
            node-key="id"
            :filter-node-method="filterNode"
            :default-expand-all="true"
            :expand-on-click-node="false"
            highlight-current
            class="menu-tree"
            @node-click="onTreeClick"
          >
            <template #default="{ data }">
              <span class="tree-node">
                <span class="node-name">{{ data.menuName }}</span>
                <el-tag
                  v-if="data.menuType !== 'M'"
                  size="small"
                  :type="data.menuType === 'C' ? 'primary' : 'info'"
                  effect="plain"
                  class="ml-1"
                >
                  {{ menuTypeMap[data.menuType] }}
                </el-tag>
              </span>
            </template>
          </el-tree>
        </div>
      </aside>

      <!-- 右侧主区 -->
      <el-main class="main-pane">
        <div class="parent-bar">
          <span class="parent-label">
            父节点:
            <el-tag size="small" :type="selectedNode ? 'primary' : 'info'">
              {{ parentLabel }}
            </el-tag>
          </span>
          <span class="parent-count">
            共 <b>{{ total }}</b> 项
          </span>
        </div>

        <div class="table-box">
          <el-table
            :data="dataList"
            row-key="id"
            border
            height="100%"
            @selection-change="selectionChange"
          >
            <el-table-column type="selection" width="45" align="center" />
            <el-table-column prop="id" label="ID" width="70" align="center" />
            <el-table-column
              prop="menuName"
              label="菜单名称"
              min-width="200"
              show-overflow-tooltip
            >
              <template #default="{ row }">
                <el-icon v-if="row.icon" class="mr-1">
                  <component :is="row.icon" />
                </el-icon>
                <span>{{ row.menuName }}</span>
              </template>
            </el-table-column>
            <el-table-column label="类型" align="center" width="80">
              <template #default="{ row }">
                <el-tag
                  :type="
                    row.menuType === 'M'
                      ? 'warning'
                      : row.menuType === 'C'
                        ? 'primary'
                        : 'info'
                  "
                  size="small"
                >
                  {{ menuTypeMap[row.menuType] }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="icon" label="图标" align="center" width="80">
              <template #default="{ row }">
                <el-icon v-if="row.icon">
                  <component :is="row.icon" />
                </el-icon>
                <span v-else>-</span>
              </template>
            </el-table-column>
            <el-table-column
              prop="sort"
              label="排序"
              align="center"
              width="80"
            />
            <el-table-column
              prop="permission"
              label="权限标识"
              min-width="160"
              show-overflow-tooltip
            />
            <el-table-column
              prop="component"
              label="组件路径"
              min-width="200"
              show-overflow-tooltip
            />
            <el-table-column label="状态" align="center" width="100">
              <template #default="{ row }">
                <el-switch
                  v-model="row.status"
                  :active-value="0"
                  :inactive-value="1"
                  active-text="显示"
                  inactive-text="隐藏"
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
              width="240"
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
                <el-button link type="primary" @click="copyMenu(row)">
                  <el-icon size="15" class="mr-1">
                    <CopyDocument />
                  </el-icon>
                  复制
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
    </div>

    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="820px"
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
            <el-form-item label="菜单类型">
              <el-radio-group v-model="form.menuType">
                <el-radio-button value="M">目录</el-radio-button>
                <el-radio-button value="C">菜单</el-radio-button>
                <el-radio-button value="F">按钮</el-radio-button>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="上级菜单">
              <el-tree-select
                v-model="form.parentId"
                :data="treeOptions"
                :props="{ label: 'label' }"
                check-strictly
                node-key="id"
                clearable
                placeholder="顶级"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="菜单名称" prop="menuName">
              <el-input v-model="form.menuName" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="菜单图标">
              <el-input v-model="form.icon" placeholder="如:Setting" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="路由地址">
              <el-input v-model="form.path" placeholder="如:system/user" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="组件路径">
              <el-input
                v-model="form.component"
                placeholder="如:system/user/index"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="权限标识">
              <el-input v-model="form.permission" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="路由参数">
              <el-input v-model="form.queryParam" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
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
            <el-form-item label="显示状态">
              <el-radio-group v-model="form.visible">
                <el-radio-button :value="0">显示</el-radio-button>
                <el-radio-button :value="1">隐藏</el-radio-button>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="菜单状态">
              <el-radio-group v-model="form.status">
                <el-radio-button :value="0">正常</el-radio-button>
                <el-radio-button :value="1">停用</el-radio-button>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="是否外链">
              <el-radio-group v-model="form.isFrame">
                <el-radio-button :value="0">是</el-radio-button>
                <el-radio-button :value="1">否</el-radio-button>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="是否缓存">
              <el-radio-group v-model="form.isCache">
                <el-radio-button :value="0">缓存</el-radio-button>
                <el-radio-button :value="1">不缓存</el-radio-button>
              </el-radio-group>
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

    <MenuSortDialog
      ref="sortDialogRef"
      title="调整菜单顺序"
      :load-tree="listMenuTree"
      :api-fn="treeSortMenu"
      @success="loadData"
    />
  </div>
</template>

<style scoped lang="scss">
.menu-page {
  height: 100%;
  overflow: hidden;
  display: flex;
  flex-direction: column;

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

  .layout {
    flex: 1;
    display: flex;
    gap: 12px;
    padding: 12px 16px 0;
    min-height: 0;
  }

  .tree-pane {
    width: 260px;
    flex-shrink: 0;
    background: #fff;
    border: 1px solid var(--border);
    border-radius: 4px;
    display: flex;
    flex-direction: column;
    overflow: hidden;

    .tree-header {
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding: 8px 12px;
      border-bottom: 1px solid var(--border);
      font-size: 14px;
      font-weight: 500;
      color: #333;
    }

    .tree-body {
      flex: 1;
      display: flex;
      flex-direction: column;
      overflow: hidden;
      padding: 8px;
    }

    .tree-filter {
      margin-bottom: 8px;
    }

    .tree-all {
      padding: 6px 12px;
      margin-bottom: 4px;
      border-radius: 4px;
      cursor: pointer;
      font-size: 14px;
      color: #333;
      transition: background-color 0.2s;

      &:hover {
        background-color: #f5f7fa;
      }

      &.is-active {
        background-color: var(--el-color-primary-light-9);
        color: var(--el-color-primary);
        font-weight: 500;
      }
    }

    .menu-tree {
      flex: 1;
      overflow: auto;
    }

    .tree-node {
      display: inline-flex;
      align-items: center;
      flex: 1;
      width: 100%;
    }

    :deep(.el-tree-node__content) {
      height: 32px;
    }
  }

  .main-pane {
    flex: 1;
    min-width: 0;
    padding: 0;
    display: flex;
    flex-direction: column;
    overflow: hidden;
  }

  .parent-bar {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 8px 12px;
    margin-bottom: 8px;
    background: #fff;
    border: 1px solid var(--border);
    border-radius: 4px;

    .parent-label {
      font-size: 14px;
      color: #666;
    }

    .parent-count {
      font-size: 13px;
      color: #999;

      b {
        color: var(--theme);
        font-weight: 600;
        margin: 0 2px;
      }
    }
  }

  .table-box {
    flex: 1;
    overflow: auto;
    background: #fff;
    border: 1px solid var(--border);
    border-radius: 4px;
  }

  .page-box {
    display: flex;
    justify-content: center;
    width: 100%;
    padding: 12px 0;
  }

  :deep(.el-dialog .el-radio-group) {
    width: 100%;

    .el-radio-button {
      flex: 1;
    }
  }
}
</style>
