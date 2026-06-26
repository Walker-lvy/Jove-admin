<script setup lang="ts">
import { ref, nextTick, onBeforeUnmount } from "vue";
import { message } from "@/utils/message";
import Sortable from "sortablejs";

interface SortItem {
  id: number;
  sort: number;
  name?: string;
}

const props = defineProps<{
  title?: string;
  apiFn: (items: SortItem[]) => Promise<any>;
}>();

const emit = defineEmits<{
  success: [];
}>();

const visible = ref(false);
const loading = ref(false);
const list = ref<SortItem[]>([]);
const listRef = ref<HTMLElement>();
let sortableInstance: Sortable | null = null;

function open(items: SortItem[]) {
  list.value = items.map((item, index) => ({
    ...item,
    sort: index + 1
  }));
  visible.value = true;
  nextTick(() => initSortable());
}

function initSortable() {
  destroySortable();
  if (!listRef.value) return;
  sortableInstance = Sortable.create(listRef.value, {
    animation: 200,
    handle: ".drag-handle",
    onEnd(evt: Sortable.SortableEvent) {
      const { oldIndex, newIndex } = evt;
      if (oldIndex === undefined || newIndex === undefined) return;
      const moved = list.value.splice(oldIndex, 1)[0];
      list.value.splice(newIndex, 0, moved);
      updateSortValues();
    }
  });
}

function destroySortable() {
  if (sortableInstance) {
    sortableInstance.destroy();
    sortableInstance = null;
  }
}

function updateSortValues() {
  list.value.forEach((item, index) => {
    item.sort = index + 1;
  });
}

async function handleConfirm() {
  loading.value = true;
  try {
    await props.apiFn(list.value);
    message("排序更新成功", { type: "success" });
    visible.value = false;
    emit("success");
  } finally {
    loading.value = false;
  }
}

onBeforeUnmount(() => destroySortable());

defineExpose({ open });
</script>

<template>
  <el-dialog
    v-model="visible"
    :title="props.title || '调整顺序'"
    width="420px"
    destroy-on-close
    @closed="destroySortable"
  >
    <el-empty v-if="!list.length" description="暂无可排序的项目" />
    <div v-else ref="listRef" class="sort-list">
      <div v-for="(item, index) in list" :key="item.id" class="sort-item">
        <span class="drag-handle">
          <el-icon><Rank /></el-icon>
        </span>
        <span class="sort-index">{{ index + 1 }}</span>
        <span class="sort-name">{{ item.name || `#${item.id}` }}</span>
      </div>
    </div>
    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button
        type="primary"
        :loading="loading"
        :disabled="!list.length"
        @click="handleConfirm"
      >
        确定
      </el-button>
    </template>
  </el-dialog>
</template>

<style scoped lang="scss">
.sort-list {
  display: flex;
  flex-direction: column;
  gap: 6px;
  max-height: 400px;
  overflow-y: auto;
}

.sort-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 12px;
  background: var(--el-fill-color-lighter);
  border-radius: 6px;
  transition: background-color 0.2s;

  &:hover {
    background: var(--el-fill-color-light);
  }
}

.drag-handle {
  cursor: grab;
  color: var(--el-text-color-secondary);
  display: flex;
  align-items: center;

  &:active {
    cursor: grabbing;
  }
}

.sort-index {
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--el-color-primary-light-9);
  color: var(--el-color-primary);
  border-radius: 4px;
  font-size: 12px;
  font-weight: 500;
  flex-shrink: 0;
}

.sort-name {
  flex: 1;
  font-size: 14px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
</style>
