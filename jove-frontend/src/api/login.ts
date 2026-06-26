import { http } from "@/utils/http";
import type {
  LoginParams,
  LoginResult,
  CaptchaResult,
  UserInfo
} from "./system/types";

/** 登录 */
export const loginApi = (data: LoginParams) => {
  return http.request<LoginResult>("post", "/auth/login", { data });
};

/** 获取验证码 */
export const getCaptchaApi = () => {
  return http.request<CaptchaResult>("get", "/auth/captcha");
};

/** 获取用户信息 */
export const getUserInfoApi = () => {
  return http.request<UserInfo>("get", "/auth/getInfo");
};

/** 修改密码 */
export const changePasswordApi = (data: {
  oldPassword: string;
  newPassword: string;
}) => {
  return http.request("post", "/auth/changePassword", { data });
};

/** 退出登录 */
export const logoutApi = () => {
  return http.request("post", "/auth/logout");
};
