import { http } from "@/utils/http";
import type {
  R,
  PageQuery,
  PageResult,
  SysJob,
  SysJobLog
} from "../system/types";

// Job
export function listJob(params: PageQuery) {
  return http.request<PageResult<SysJob>>("get", "/monitor/job/list", {
    params
  });
}

export function getJob(jobId: number) {
  return http.request<SysJob>("get", `/monitor/job/${jobId}`);
}

export function addJob(data: Partial<SysJob>) {
  return http.request<R<void>>("post", "/monitor/job", { data });
}

export function updateJob(data: Partial<SysJob>) {
  return http.request<R<void>>("put", "/monitor/job", { data });
}

export function deleteJob(ids: string) {
  return http.request<R<void>>("delete", `/monitor/job/${ids}`);
}

export function changeJobStatus(data: {
  jobId: number;
  jobGroup: string;
  status: number;
}) {
  return http.request<R<void>>("put", "/monitor/job/changeStatus", {
    data: { id: data.jobId, status: data.status }
  });
}

export function runJob(jobId: number, jobGroup: string) {
  return http.request<R<void>>("put", `/monitor/job/run/${jobId}`, {
    data: { jobGroup }
  });
}

// Job Log
export function listJobLog(
  params: PageQuery & { jobGroup?: string; jobName?: string; jobId?: number }
) {
  return http.request<PageResult<SysJobLog>>("get", "/monitor/jobLog/list", {
    params
  });
}

export function deleteJobLog(ids: string) {
  return http.request<R<void>>("delete", `/monitor/jobLog/${ids}`);
}

export function cleanJobLog() {
  return http.request<R<void>>("delete", "/monitor/jobLog/clean");
}
