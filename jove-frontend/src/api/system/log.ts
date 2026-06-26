import { http } from "@/utils/http";
import type {
  R,
  PageQuery,
  PageResult,
  SysOperLog,
  SysLoginLog
} from "./types";

// Oper Log
export function listOperLog(params: PageQuery) {
  return http.request<PageResult<SysOperLog>>("get", "/monitor/operlog/list", {
    params
  });
}

export function cleanOperLog() {
  return http.request<R<void>>("delete", "/monitor/operlog/clean");
}

// Login Log
export function listLoginLog(params: PageQuery) {
  return http.request<PageResult<SysLoginLog>>(
    "get",
    "/monitor/logininfor/list",
    { params }
  );
}

export function cleanLoginLog() {
  return http.request<R<void>>("delete", "/monitor/logininfor/clean");
}
