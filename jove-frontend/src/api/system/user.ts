import { http } from "@/utils/http";
import type {
  R,
  PageResult,
  SysUser,
  SysUserDetail,
  SysUserForm,
  SysUserQuery
} from "./types";

export function listUser(params: SysUserQuery) {
  return http.request<PageResult<SysUser>>("get", "/system/user/list", {
    params
  });
}

export function getUser(userId: number) {
  return http.request<SysUserDetail>("get", `/system/user/${userId}`);
}

export function addUser(data: SysUserForm) {
  return http.request<R<void>>("post", "/system/user", { data });
}

export function updateUser(data: SysUserForm) {
  return http.request<R<void>>("put", "/system/user", { data });
}

export function deleteUser(userIds: string) {
  return http.request<R<void>>("delete", `/system/user/${userIds}`);
}

export function resetUserPwd(userId: number, newPassword: string) {
  return http.request<R<void>>("put", "/system/user/resetPwd", {
    data: { userId, newPassword }
  });
}

export function changeUserStatus(userId: number, status: number) {
  return http.request<R<void>>("put", "/system/user/changeStatus", {
    data: { userId, status }
  });
}
