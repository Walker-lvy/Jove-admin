import { http } from "@/utils/http";
import type { R, PageQuery, PageResult, SysConfig } from "./types";

export function listConfig(params: PageQuery) {
  return http.request<PageResult<SysConfig>>("get", "/system/config/list", {
    params
  });
}

export function getConfig(configId: number) {
  return http.request<SysConfig>("get", `/system/config/${configId}`);
}

export function getConfigByKey(configKey: string) {
  return http.request<SysConfig>(
    "get",
    `/system/config/configKey/${configKey}`
  );
}

export function addConfig(data: Partial<SysConfig>) {
  return http.request<R<void>>("post", "/system/config", { data });
}

export function updateConfig(data: Partial<SysConfig>) {
  return http.request<R<void>>("put", "/system/config", { data });
}

export function deleteConfig(configIds: string) {
  return http.request<R<void>>("delete", `/system/config/${configIds}`);
}
