import { http } from "@/utils/http";
import type { R, SysMenu, SysMenuTreeSelect } from "./types";

interface PageResult<T> {
  list: T[];
  total: number;
}

export function listMenu(params?: Record<string, any>) {
  return http.request<PageResult<SysMenu>>("get", "/system/menu/list", {
    params
  });
}

export function listMenuTree() {
  return http.request<SysMenu[]>("get", "/system/menu/tree");
}

export function currentMenuTree() {
  return http.request<SysMenu[]>("get", "/system/menu/current");
}

export function getMenu(menuId: number) {
  return http.request<SysMenu>("get", `/system/menu/${menuId}`);
}

export function menuTreeSelect() {
  return http.request<SysMenuTreeSelect[]>("get", "/system/menu/treeselect");
}

export function addMenu(data: Partial<SysMenu>) {
  return http.request<R<void>>("post", "/system/menu", { data });
}

export function updateMenu(data: Partial<SysMenu>) {
  return http.request<R<void>>("put", "/system/menu", { data });
}

export function deleteMenu(menuId: number) {
  return http.request<R<void>>("delete", `/system/menu/${menuId}`);
}

export function changeMenuStatus(menuId: number, status: number) {
  return http.request<R<void>>("put", "/system/menu/changeStatus", {
    data: { id: menuId, status }
  });
}

export function updateMenuSort(items: { id: number; sort: number }[]) {
  return http.request<R<void>>("put", "/system/menu/sort", { data: items });
}

export function treeSortMenu(
  items: { id: number; parentId: number; sort: number }[]
) {
  return http.request<R<void>>("put", "/system/menu/treeSort", { data: items });
}
