export const COMMON_STATUS_NORMAL = 0;
export const COMMON_STATUS_DISABLED = 1;

export function toggleCommonStatus(status: number) {
  return status === COMMON_STATUS_NORMAL
    ? COMMON_STATUS_DISABLED
    : COMMON_STATUS_NORMAL;
}
