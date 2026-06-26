export const HTTP_ERROR_NOTIFIED = "__http_error_notified__";

export type NotifiedHttpError = {
  [HTTP_ERROR_NOTIFIED]?: true;
};

export function markHttpErrorNotified<T extends object>(error: T): T {
  (error as NotifiedHttpError)[HTTP_ERROR_NOTIFIED] = true;
  return error;
}

export function isHttpErrorNotified(error: unknown): boolean {
  return Boolean(
    error &&
    typeof error === "object" &&
    (error as NotifiedHttpError)[HTTP_ERROR_NOTIFIED]
  );
}
