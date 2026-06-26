import { http } from "@/utils/http";
import type { R, SysDept } from "./types";

export function listDept(params?: Record<string, any>) {
  return http.request<SysDept[]>("get", "/system/dept/list", { params });
}

export function listDeptTree() {
  return http.request<SysDept[]>("get", "/system/dept/tree");
}

export function getDept(deptId: number) {
  return http.request<SysDept>("get", `/system/dept/${deptId}`);
}

export function addDept(data: Partial<SysDept>) {
  return http.request<R<void>>("post", "/system/dept", { data });
}

export function updateDept(data: Partial<SysDept>) {
  return http.request<R<void>>("put", "/system/dept", { data });
}

export function deleteDept(deptId: number) {
  return http.request<R<void>>("delete", `/system/dept/${deptId}`);
}

export function changeDeptStatus(deptId: number, status: number) {
  return http.request<R<void>>("put", "/system/dept/changeStatus", {
    data: { id: deptId, status }
  });
}

export function updateDeptSort(items: { id: number; sort: number }[]) {
  return http.request<R<void>>("put", "/system/dept/sort", { data: items });
}
