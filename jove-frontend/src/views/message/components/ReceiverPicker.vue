<script setup lang="ts">
import { computed, onMounted, ref, watch } from "vue";
import { listUser } from "@/api/system/user";
import { listDeptTree } from "@/api/system/dept";
import type { SysUser, SysDept } from "@/api/system/types";
import type { ReceiverType } from "@/api/system/types";
import { useUserStoreHook } from "@/store/modules/user";
import { hasPerms } from "@/utils/auth";

const props = defineProps<{
  modelValue: ReceiverType;
  receiverIds: number[];
}>();

const emit = defineEmits<{
  (e: "update:modelValue", v: ReceiverType): void;
  (e: "update:receiverIds", v: number[]): void;
}>();

const tab = ref<ReceiverType>(props.modelValue);
watch(
  () => props.modelValue,
  v => (tab.value = v)
);
watch(tab, v => emit("update:modelValue", v));

const canPickAll = computed(() => hasPerms("message:send"));

const users = ref<SysUser[]>([]);
const userLoading = ref(false);
const userKeyword = ref("");
const checkedUsers = ref<number[]>([...props.receiverIds]);

watch(
  () => props.receiverIds,
  v => (checkedUsers.value = [...v]),
  { deep: true }
);
watch(checkedUsers, v => emit("update:receiverIds", [...v]), { deep: true });

async function loadUsers() {
  userLoading.value = true;
  try {
    const res = await listUser({
      pageNum: 1,
      pageSize: 50,
      username: userKeyword.value
    } as any);
    users.value = (res as any).list || res || [];
  } finally {
    userLoading.value = false;
  }
}

const deptTree = ref<SysDept[]>([]);
const deptLoading = ref(false);
const checkedDepts = ref<number[]>([...props.receiverIds]);
watch(
  () => props.receiverIds,
  v => (checkedDepts.value = [...v]),
  { deep: true }
);
watch(checkedDepts, v => emit("update:receiverIds", [...v]), { deep: true });

async function loadDeptTree() {
  deptLoading.value = true;
  try {
    deptTree.value = (await listDeptTree()) as SysDept[];
  } finally {
    deptLoading.value = false;
  }
}

onMounted(() => {
  loadUsers();
  loadDeptTree();
});
</script>

<template>
  <div class="receiver-picker">
    <el-radio-group v-model="tab" class="mb-2">
      <el-radio-button value="ALL" :disabled="!canPickAll"
        >所有人</el-radio-button
      >
      <el-radio-button value="USER">指定用户</el-radio-button>
      <el-radio-button value="DEPT">指定部门</el-radio-button>
    </el-radio-group>

    <div v-if="tab === 'ALL'" class="hint">
      将向所有<span class="text-red-500">启用中</span>的用户发送
    </div>

    <div v-else-if="tab === 'USER'" v-loading="userLoading" class="user-pane">
      <div class="search">
        <el-input
          v-model="userKeyword"
          placeholder="按账号/昵称搜索"
          clearable
          @keyup.enter="loadUsers"
          @clear="loadUsers"
        >
          <template #append>
            <el-button @click="loadUsers">搜索</el-button>
          </template>
        </el-input>
      </div>
      <el-checkbox-group v-model="checkedUsers" class="user-list">
        <div v-for="u in users" :key="u.id" class="user-item">
          <el-checkbox :value="u.id" :label="u.id">
            <span>{{ u.nickname || u.username }}</span>
            <span class="text-gray-400 text-xs ml-2">
              {{ u.deptName || "-" }}
            </span>
          </el-checkbox>
        </div>
      </el-checkbox-group>
      <div class="footer">
        已选 <b>{{ checkedUsers.length }}</b> 人
      </div>
    </div>

    <div v-else-if="tab === 'DEPT'" v-loading="deptLoading" class="dept-pane">
      <el-tree
        ref="deptTreeRef"
        :data="deptTree"
        :props="{ label: 'deptName', children: 'children' }"
        show-checkbox
        node-key="deptId"
        :default-checked-keys="checkedDepts"
        @check="
          (nodes: any) =>
            emit(
              'update:receiverIds',
              (nodes.checkedKeys || []).map((k: any) => Number(k))
            )
        "
      />
      <div class="footer">
        已选 <b>{{ checkedDepts.length }}</b> 个部门
      </div>
    </div>
  </div>
</template>

<style scoped lang="scss">
.receiver-picker {
  width: 100%;
}
.hint {
  padding: 8px 12px;
  background: var(--el-fill-color-light);
  border-radius: 4px;
  color: var(--el-text-color-secondary);
}
.user-pane {
  border: 1px solid var(--el-border-color);
  border-radius: 4px;
  padding: 8px;
  max-height: 280px;
  display: flex;
  flex-direction: column;
  .search {
    margin-bottom: 8px;
  }
  .user-list {
    flex: 1;
    overflow: auto;
  }
  .user-item {
    padding: 4px 0;
  }
  .footer {
    border-top: 1px solid var(--el-border-color-lighter);
    padding-top: 6px;
    color: var(--el-text-color-secondary);
  }
}
.dept-pane {
  border: 1px solid var(--el-border-color);
  border-radius: 4px;
  padding: 8px;
  max-height: 320px;
  overflow: auto;
}
</style>
