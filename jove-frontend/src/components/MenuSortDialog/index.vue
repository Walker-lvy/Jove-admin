<script setup lang="ts">
import { ref, nextTick, onBeforeUnmount } from "vue";
import { message } from "@/utils/message";
import Sortable from "sortablejs";

interface TreeNode {
  id: number;
  menuName: string;
  parentId?: number;
  sort?: number;
  children?: TreeNode[];
}

const props = defineProps<{
  title?: string;
  loadTree: () => Promise<TreeNode[]>;
  apiFn: (
    items: { id: number; parentId: number; sort: number }[]
  ) => Promise<any>;
}>();

const emit = defineEmits<{
  success: [];
}>();

const visible = ref(false);
const loading = ref(false);
const treeData = ref<TreeNode[]>([]);
const treeRef = ref();
let sortableInstances: Sortable[] = [];

function open() {
  visible.value = true;
  loadData();
}

async function loadData() {
  loading.value = true;
  try {
    treeData.value = await props.loadTree();
    nextTick(() => initAllSortable());
  } finally {
    loading.value = false;
  }
}

function initAllSortable() {
  destroyAllSortable();
  const el = treeRef.value?.$el;
  if (!el) return;

  const rows = el.querySelectorAll(".el-tree-node__content");
  rows.forEach((row: HTMLElement) => {
    const instance = Sortable.create(row, {
      group: "menu-sort",
      animation: 200,
      handle: ".drag-handle",
      onEnd(evt) {
        handleDragEnd(evt);
      }
    });
    sortableInstances.push(instance);
  });
}

function handleDragEnd(evt: Sortable.SortableEvent) {
  const { from, to, oldIndex, newIndex, item } = evt;
  if (oldIndex === undefined || newIndex === undefined) return;

  const fromNodeId = Number(from.dataset.nodeId);
  const toNodeId = Number(to.dataset.nodeId);

  // Find source and target nodes in tree
  const fromNode = findNode(treeData.value, fromNodeId);
  const toNode = findNode(treeData.value, toNodeId);

  if (!fromNode || !toNode) return;

  // Move item between parent nodes
  const fromChildren = fromNode.children || [];
  const toChildren = toNode.children || [];

  if (from === to) {
    // Same parent - just reorder
    const moved = fromChildren.splice(oldIndex, 1)[0];
    fromChildren.splice(newIndex, 0, moved);
  } else {
    // Different parents - move node
    const moved = fromChildren.splice(oldIndex, 1)[0];
    if (moved) {
      toChildren.splice(newIndex, 0, moved);
    }
  }

  nextTick(() => initAllSortable());
}

function findNode(nodes: TreeNode[], id: number): TreeNode | null {
  for (const node of nodes) {
    if (node.id === id) return node;
    if (node.children) {
      const found = findNode(node.children, id);
      if (found) return found;
    }
  }
  return null;
}

function collectSortData(): { id: number; parentId: number; sort: number }[] {
  const result: { id: number; parentId: number; sort: number }[] = [];

  function traverse(nodes: TreeNode[], parentId: number) {
    nodes.forEach((node, index) => {
      result.push({
        id: node.id,
        parentId,
        sort: index + 1
      });
      if (node.children?.length) {
        traverse(node.children, node.id);
      }
    });
  }

  traverse(treeData.value, 0);
  return result;
}

async function handleConfirm() {
  const sortData = collectSortData();
  loading.value = true;
  try {
    await props.apiFn(sortData);
    message("排序更新成功", { type: "success" });
    visible.value = false;
    emit("success");
  } finally {
    loading.value = false;
  }
}

function destroyAllSortable() {
  sortableInstances.forEach(instance => instance.destroy());
  sortableInstances = [];
}

onBeforeUnmount(() => destroyAllSortable());

defineExpose({ open });
</script>

<template>
  <el-dialog
    v-model="visible"
    :title="props.title || '调整菜单顺序'"
    width="500px"
    destroy-on-close
    @closed="destroyAllSortable"
  >
    <div v-loading="loading" class="tree-container">
      <el-empty
        v-if="!loading && !treeData.length"
        description="暂无菜单数据"
      />
      <el-tree
        v-else
        ref="treeRef"
        :data="treeData"
        node-key="id"
        :props="{ children: 'children', label: 'menuName' }"
        default-expand-all
        draggable
        :allow-drop="() => true"
        class="sort-tree"
      >
        <template #default="{ data }">
          <span class="tree-node-content">
            <el-icon class="drag-handle"><Rank /></el-icon>
            <span class="node-label">{{ data.menuName }}</span>
          </span>
        </template>
      </el-tree>
    </div>
    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" :loading="loading" @click="handleConfirm">
        确定
      </el-button>
    </template>
  </el-dialog>
</template>

<style scoped lang="scss">
.tree-container {
  max-height: 400px;
  overflow-y: auto;
  border: 1px solid var(--el-border-color-lighter);
  border-radius: 4px;
  padding: 8px;
}

.sort-tree {
  :deep(.el-tree-node__content) {
    height: 36px;
    border-radius: 4px;
    margin-bottom: 2px;

    &:hover {
      background: var(--el-fill-color-light);
    }
  }

  :deep(.el-tree-node.is-drop-child > .el-tree-node__content) {
    background: var(--el-color-primary-light-9);
  }
}

.tree-node-content {
  display: flex;
  align-items: center;
  gap: 8px;
  flex: 1;
}

.drag-handle {
  cursor: grab;
  color: var(--el-text-color-secondary);

  &:active {
    cursor: grabbing;
  }
}

.node-label {
  font-size: 14px;
}
</style>
