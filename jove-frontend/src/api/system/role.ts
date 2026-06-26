import { http } from "@/utils/http";
import type { R, PageQuery, PageResult, SysRole } from "./types";

export function listRole(params: PageQuery) {
  return http.request<PageResult<SysRole>>("get", "/system/role/list", {
    params
  });
}

export function getRole(roleId: number) {
  return http.request<SysRole>("get", `/system/role/${roleId}`);
}

export function addRole(data: Partial<SysRole>) {
  return http.request<R<void>>("post", "/system/role", { data });
}

export function updateRole(data: Partial<SysRole>) {
  return http.request<R<void>>("put", "/system/role", { data });
}

export function deleteRole(roleIds: string) {
  return http.request<R<void>>("delete", `/system/role/${roleIds}`);
}

export function changeRoleStatus(roleId: number, status: number) {
  return http.request<R<void>>("put", "/system/role/changeStatus", {
    data: { id: roleId, status }
  });
}

export function assignDataScope(data: {
  roleId: number;
  dataScope: number;
  deptIds: number[];
}) {
  return http.request<R<void>>("put", "/system/role/assignDataScope", { data });
}

export function getRoleMenuIds(roleId: number) {
  return http.request<number[]>("get", `/system/role/${roleId}/menus`);
}

export function assignRoleMenus(roleId: number, menuIds: number[]) {
  return http.request<R<void>>("put", `/system/role/${roleId}/menus`, {
    data: menuIds
  });
}

export function updateRoleSort(items: { id: number; sort: number }[]) {
  return http.request<R<void>>("put", "/system/role/sort", { data: items });
}
