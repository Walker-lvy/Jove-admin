import { describe, expect, it } from "vitest";
import { COMMON_STATUS_DISABLED, COMMON_STATUS_NORMAL } from "./status";

describe("common status convention", () => {
  it("uses 0 as normal and 1 as disabled", () => {
    expect(COMMON_STATUS_NORMAL).toBe(0);
    expect(COMMON_STATUS_DISABLED).toBe(1);
  });
});
