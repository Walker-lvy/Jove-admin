<script setup lang="ts">
import Motion from "./utils/motion";
import { useRouter } from "vue-router";
import { message } from "@/utils/message";
import { loginRules } from "./utils/rule";
import { ref, reactive, toRaw, onMounted } from "vue";
import { debounce } from "@pureadmin/utils";
import { useNav } from "@/layout/hooks/useNav";
import { useEventListener } from "@vueuse/core";
import type { FormInstance } from "element-plus";
import { useLayout } from "@/layout/hooks/useLayout";
import { useUserStoreHook } from "@/store/modules/user";
import { useMessageStoreHook } from "@/store/modules/message";
import { initRouter, getTopMenu } from "@/router/utils";
import { bg, avatar, illustration } from "./utils/static";
import { useRenderIcon } from "@/components/ReIcon/src/hooks";
import { useDataThemeChange } from "@/layout/hooks/useDataThemeChange";
import { getCaptchaApi } from "@/api/login";

import dayIcon from "@/assets/svg/day.svg?component";
import darkIcon from "@/assets/svg/dark.svg?component";
import Lock from "~icons/ri/lock-fill";
import User from "~icons/ri/user-3-fill";

defineOptions({
  name: "Login"
});

const router = useRouter();
const loading = ref(false);
const disabled = ref(false);
const ruleFormRef = ref<FormInstance>();

const { initStorage } = useLayout();
initStorage();

const { dataTheme, overallStyle, dataThemeChange } = useDataThemeChange();
dataThemeChange(overallStyle.value);
const { title } = useNav();
const messageStore = useMessageStoreHook();
const wsBaseUrl =
  (location.protocol === "https:" ? "wss://" : "ws://") + location.host;

const ruleForm = reactive({
  username: "admin",
  password: "admin123",
  code: "",
  uuid: ""
});

const captchaEnabled = ref(false);
const captchaImg = ref("");
const captchaLoading = ref(false);

const getCaptcha = async () => {
  captchaLoading.value = true;
  try {
    const res = await getCaptchaApi();
    captchaEnabled.value = res.enabled === true;
    if (!captchaEnabled.value) {
      captchaImg.value = "";
      return;
    }
    ruleForm.uuid = res.uuid ?? "";
    captchaImg.value = res.img ?? "";
    ruleForm.code = "";
  } catch {
    message("获取验证码失败", { type: "error" });
  } finally {
    captchaLoading.value = false;
  }
};

onMounted(getCaptcha);

const onLogin = async (formEl: FormInstance | undefined) => {
  if (!formEl) return;
  await formEl.validate(valid => {
    if (valid) {
      loading.value = true;
      // 关闭时不上送 code/uuid,保持请求体干净
      const payload: Record<string, string> = {
        username: ruleForm.username,
        password: ruleForm.password
      };
      if (captchaEnabled.value) {
        payload.code = ruleForm.code;
        payload.uuid = ruleForm.uuid;
      }
      useUserStoreHook()
        .loginByUsername(payload as never)
        .then(res => {
          if (res.token) {
            // 先获取用户信息（roles/permissions），再初始化路由
            return useUserStoreHook()
              .getUserInfo()
              .then(() => {
                return initRouter().then(() => {
                  disabled.value = true;
                  router
                    .push(getTopMenu(true).path)
                    .then(() => {
                      message("登录成功", { type: "success" });
                      messageStore.bootstrap(wsBaseUrl);
                    })
                    .finally(() => (disabled.value = false));
                });
              });
          } else {
            message("登录失败", { type: "error" });
            getCaptcha();
          }
        })
        .catch((err: Error & { msg?: string }) => {
          message(err?.msg || "登录失败", { type: "error" });
          if (captchaEnabled.value) getCaptcha();
        })
        .finally(() => (loading.value = false));
    }
  });
};

const immediateDebounce: any = debounce(
  formRef => onLogin(formRef),
  1000,
  true
);

useEventListener(document, "keydown", ({ code }) => {
  if (
    ["Enter", "NumpadEnter"].includes(code) &&
    !disabled.value &&
    !loading.value
  )
    immediateDebounce(ruleFormRef.value);
});
</script>

<template>
  <div class="select-none">
    <img :src="bg" class="wave" />
    <div class="flex-c absolute right-5 top-3">
      <!-- 主题 -->
      <el-switch
        v-model="dataTheme"
        inline-prompt
        :active-icon="dayIcon"
        :inactive-icon="darkIcon"
        @change="dataThemeChange"
      />
    </div>
    <div class="login-container">
      <div class="img">
        <component :is="toRaw(illustration)" />
      </div>
      <div class="login-box">
        <div class="login-form">
          <avatar class="avatar" />
          <Motion>
            <h2 class="outline-hidden">{{ title }}</h2>
          </Motion>

          <el-form
            ref="ruleFormRef"
            :model="ruleForm"
            :rules="loginRules"
            size="large"
          >
            <Motion :delay="100">
              <el-form-item
                :rules="[
                  {
                    required: true,
                    message: '请输入账号',
                    trigger: 'blur'
                  }
                ]"
                prop="username"
              >
                <el-input
                  v-model="ruleForm.username"
                  clearable
                  placeholder="账号"
                  :prefix-icon="useRenderIcon(User)"
                />
              </el-form-item>
            </Motion>

            <Motion :delay="150">
              <el-form-item prop="password">
                <el-input
                  v-model="ruleForm.password"
                  clearable
                  show-password
                  placeholder="密码"
                  :prefix-icon="useRenderIcon(Lock)"
                />
              </el-form-item>
            </Motion>

            <Motion v-if="captchaEnabled" :delay="200">
              <el-form-item
                prop="code"
                :rules="[
                  {
                    required: true,
                    message: '请输入验证码',
                    trigger: 'blur'
                  }
                ]"
              >
                <el-input
                  v-model="ruleForm.code"
                  clearable
                  placeholder="验证码"
                  maxlength="6"
                  minlength="4"
                  @keyup.enter="immediateDebounce(ruleFormRef)"
                >
                  <template #append>
                    <div
                      class="captcha-box"
                      :class="{ 'is-loading': captchaLoading }"
                      @click="getCaptcha"
                    >
                      <img
                        v-if="captchaImg"
                        :src="captchaImg"
                        alt="验证码"
                        class="captcha-img"
                      />
                      <span v-else class="captcha-placeholder">加载中</span>
                    </div>
                  </template>
                </el-input>
              </el-form-item>
            </Motion>

            <Motion :delay="250">
              <el-button
                class="w-full mt-4!"
                size="default"
                type="primary"
                :loading="loading"
                :disabled="disabled"
                @click="onLogin(ruleFormRef)"
              >
                登录
              </el-button>
            </Motion>
          </el-form>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
@import url("@/style/login.css");
</style>

<style lang="scss" scoped>
:deep(.el-input-group__append, .el-input-group__prepend) {
  padding: 0;
  background-color: transparent;
  border: none;
}

:deep(.el-input-group__append) {
  .captcha-box {
    width: 120px;
    height: 40px;
    display: flex;
    align-items: center;
    justify-content: center;
    cursor: pointer;
    border-radius: 4px;
    overflow: hidden;
    transition: opacity 0.2s;

    &.is-loading {
      opacity: 0.6;
      pointer-events: none;
    }

    &:hover .captcha-img {
      filter: brightness(0.95);
    }
  }

  .captcha-img {
    width: 120px;
    height: 40px;
    display: block;
    user-select: none;
    -webkit-user-drag: none;
  }

  .captcha-placeholder {
    color: #999;
    font-size: 12px;
  }
}
</style>
