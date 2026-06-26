import { http } from "@/utils/http";
import type { R, PageQuery, PageResult, SysFile } from "../system/types";

export function uploadFile(file: File, bizModule?: string, bizId?: string) {
  const formData = new FormData();
  formData.append("file", file);
  if (bizModule) formData.append("bizModule", bizModule);
  if (bizId) formData.append("bizId", bizId);
  return http.request<SysFile>("post", "/file/upload", {
    data: formData,
    headers: { "Content-Type": "multipart/form-data" }
  });
}

export function downloadFile(id: number) {
  return http.request<Blob>("get", `/file/download/${id}`, {
    responseType: "blob"
  });
}

export function listFile(
  params: PageQuery & { bizModule?: string; bizId?: string }
) {
  return http.request<PageResult<SysFile>>("get", "/file/list", { params });
}

export function deleteFile(ids: string) {
  return http.request<R<void>>("delete", `/file/${ids}`);
}

export function listBizFile(
  params: PageQuery & { bizModule: string; bizId: string }
) {
  return http.request<PageResult<SysFile>>("get", "/file/biz", { params });
}

export function deleteBizFile(ids: string) {
  return http.request<R<void>>("delete", "/file/biz", { data: { ids } });
}
