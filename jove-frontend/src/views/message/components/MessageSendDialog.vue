<script setup lang="ts">
import { computed, reactive, ref } from "vue";
import type { FormInstance } from "element-plus";
import { ElMessage } from "element-plus";
import {
  saveDraftMessage,
  sendDraftMessage,
  sendMessage,
  updateDraftMessage
} from "@/api/message";
import type {
  MessageDetailVo,
  ReceiverType,
  SendMessageForm,
  SendType
} from "@/api/system/types";
import ReceiverPicker from "./ReceiverPicker.vue";

const emit = defineEmits<{ (e: "success"): void }>();

const visible = ref(false);
const formRef = ref<FormInstance>();
const submitting = ref(false);
const savingDraft = ref(false);
const draftId = ref<number | null>(null);

const dialogTitle = computed(() => (draftId.value ? "编辑草稿" : "发送消息"));

const form = reactive({
  title: "",
  content: "",
  msgCategory: "notice",
  receiverType: "ALL" as ReceiverType,
  receiverIds: [] as number[],
  link: "",
  sendType: "INSTANT" as SendType,
  scheduledTime: ""
});

const rules = {
  title: [{ required: true, message: "请输入标题", trigger: "blur" }],
  content: [{ required: true, message: "请输入内容", trigger: "blur" }],
  receiverIds: [
    {
      validator(_: any, _v: any, cb: any) {
        if (form.receiverType === "ALL") return cb();
        if (!form.receiverIds || form.receiverIds.length === 0) {
          return cb(new Error("请选择接收人"));
        }
        cb();
      },
      trigger: "change"
    }
  ],
  scheduledTime: [
    {
      validator(_: any, _v: any, cb: any) {
        if (form.sendType === "INSTANT") return cb();
        if (!form.scheduledTime) return cb(new Error("请选择定时发送时间"));
        if (new Date(form.scheduledTime).getTime() <= Date.now()) {
          return cb(new Error("定时时间需在当前时间之后"));
        }
        cb();
      },
      trigger: "change"
    }
  ]
};

function resetForm() {
  Object.assign(form, {
    title: "",
    content: "",
    msgCategory: "notice",
    receiverType: "ALL",
    receiverIds: [],
    link: "",
    sendType: "INSTANT",
    scheduledTime: ""
  });
  draftId.value = null;
}

function open(draft?: MessageDetailVo) {
  resetForm();
  if (draft) {
    draftId.value = draft.id;
    Object.assign(form, {
      title: draft.title || "",
      content: draft.content || "",
      msgCategory: draft.msgCategory || "notice",
      receiverType: draft.receiverType || "ALL",
      receiverIds: draft.receiverIds || [],
      link: draft.link || "",
      sendType: draft.sendType || "INSTANT",
      scheduledTime: draft.scheduledTime || ""
    });
  }
  visible.value = true;
}

defineExpose({ open });

function buildPayload(): SendMessageForm {
  const payload: SendMessageForm = {
    title: form.title,
    content: form.content,
    msgCategory: form.msgCategory,
    receiverType: form.receiverType,
    receiverIds: form.receiverType === "ALL" ? [] : form.receiverIds,
    sendType: form.sendType
  };
  if (form.link) payload.link = form.link;
  if (form.sendType === "SCHEDULED")
    payload.scheduledTime = form.scheduledTime;
  return payload;
}

async function validateForm() {
  if (!formRef.value) return false;
  return await formRef.value.validate().catch(() => false);
}

async function onSaveDraft() {
  const valid = await validateForm();
  if (!valid) return;
  savingDraft.value = true;
  try {
    const payload = buildPayload();
    if (draftId.value) {
      await updateDraftMessage(draftId.value, payload);
    } else {
      draftId.value = await saveDraftMessage(payload);
    }
    ElMessage.success("草稿已保存");
    visible.value = false;
    emit("success");
  } catch (e: any) {
    ElMessage.error(e?.msg || "保存草稿失败");
  } finally {
    savingDraft.value = false;
  }
}

async function onSubmit() {
  const valid = await validateForm();
  if (!valid) return;
  submitting.value = true;
  try {
    const payload = buildPayload();
    if (draftId.value) {
      await updateDraftMessage(draftId.value, payload);
      await sendDraftMessage(draftId.value);
    } else {
      await sendMessage(payload);
    }
    ElMessage.success(
      form.sendType === "INSTANT" ? "发送成功" : "已加入定时队列"
    );
    visible.value = false;
    emit("success");
  } catch (e: any) {
    ElMessage.error(e?.msg || "发送失败");
  } finally {
    submitting.value = false;
  }
}
</script>

<template>
  <el-dialog
    v-model="visible"
    :title="dialogTitle"
    width="720px"
    destroy-on-close
    :close-on-click-modal="false"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
      <el-form-item label="标题" prop="title">
        <el-input
          v-model="form.title"
          placeholder="请输入标题"
          maxlength="100"
          show-word-limit
        />
      </el-form-item>

      <el-form-item label="内容" prop="content">
        <el-input
          v-model="form.content"
          type="textarea"
          :rows="5"
          maxlength="500"
          show-word-limit
          placeholder="请输入消息内容"
        />
      </el-form-item>

      <el-form-item label="分类">
        <el-radio-group v-model="form.msgCategory">
          <el-radio value="notice">通知</el-radio>
          <el-radio value="message">消息</el-radio>
          <el-radio value="event">事件</el-radio>
        </el-radio-group>
      </el-form-item>

      <el-form-item label="接收人" prop="receiverIds">
        <ReceiverPicker
          v-model="form.receiverType"
          v-model:receiverIds="form.receiverIds"
        />
      </el-form-item>

      <el-form-item label="链接">
        <el-input v-model="form.link" placeholder="可选,接收方可点击跳转" />
      </el-form-item>

      <el-form-item label="发送方式">
        <el-radio-group v-model="form.sendType">
          <el-radio value="INSTANT">立即发送</el-radio>
          <el-radio value="SCHEDULED">定时发送</el-radio>
        </el-radio-group>
      </el-form-item>

      <el-form-item
        v-if="form.sendType === 'SCHEDULED'"
        label="发送时间"
        prop="scheduledTime"
      >
        <el-date-picker
          v-model="form.scheduledTime"
          type="datetime"
          format="YYYY-MM-DD HH:mm"
          value-format="YYYY-MM-DD HH:mm:ss"
          placeholder="选择定时发送时间"
        />
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button :loading="savingDraft" @click="onSaveDraft">
        保存草稿
      </el-button>
      <el-button type="primary" :loading="submitting" @click="onSubmit">
        确认发送
      </el-button>
    </template>
  </el-dialog>
</template>
