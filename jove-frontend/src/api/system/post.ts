import { http } from "@/utils/http";
import type { R, PageQuery, PageResult, SysPost } from "./types";

export function listPost(params: PageQuery) {
  return http.request<PageResult<SysPost>>("get", "/system/post/list", {
    params
  });
}

export function getPost(postId: number) {
  return http.request<SysPost>("get", `/system/post/${postId}`);
}

export function addPost(data: Partial<SysPost>) {
  return http.request<R<void>>("post", "/system/post", { data });
}

export function updatePost(data: Partial<SysPost>) {
  return http.request<R<void>>("put", "/system/post", { data });
}

export function deletePost(postIds: string) {
  return http.request<R<void>>("delete", `/system/post/${postIds}`);
}

export function changePostStatus(postId: number, status: number) {
  return http.request<R<void>>("put", "/system/post/changeStatus", {
    data: { id: postId, status }
  });
}

export function updatePostSort(items: { id: number; sort: number }[]) {
  return http.request<R<void>>("put", "/system/post/sort", { data: items });
}
