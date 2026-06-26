import { http } from "@/utils/http";
import type { R, PageResult, SysDict, SysDictQuery } from "./types";

// 分页查询
export function listDict(params: SysDictQuery) {
  return http.request<PageResult<SysDict>>("get", "/system/dict/list", {
    params
  });
}

export function getDict(id: number) {
  return http.request<SysDict>("get", `/system/dict/${id}`);
}

export function addDict(data: Partial<SysDict>) {
  return http.request<R<void>>("post", "/system/dict", { data });
}

export function updateDict(data: Partial<SysDict>) {
  return http.request<R<void>>("put", "/system/dict", { data });
}

export function deleteDict(dictIds: string) {
  return http.request<R<void>>("delete", `/system/dict/${dictIds}`);
}

export function treeDict(params: Partial<SysDict>) {
  return http.request<SysDict[]>("get", "/system/dict/tree", {
    params
  });
}

export function treeSelectDict() {
  return http.request<SysDict[]>("get", "/system/dict/treeSelect");
}

// 按类型获取字典数据（公共缓存接口）
export function getDictDataByType(dictType: string) {
  return http.request<SysDict[]>("get", `/system/dict/type/${dictType}`);
}

export function updateDictSort(items: { id: number; sort: number }[]) {
  return http.request<R<void>>("put", "/system/dict/sort", {
    data: items
  });
}
