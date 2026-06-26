import { describe, expect, it } from "vitest";
import { isHttpErrorNotified, markHttpErrorNotified } from "./error-message";

describe("http error message marker", () => {
  it("marks errors that already triggered a global message", () => {
    const error = new Error("failed");

    expect(isHttpErrorNotified(error)).toBe(false);
    expect(markHttpErrorNotified(error)).toBe(error);
    expect(isHttpErrorNotified(error)).toBe(true);
  });

  it("treats nullable and unmarked values as not notified", () => {
    expect(isHttpErrorNotified(null)).toBe(false);
    expect(isHttpErrorNotified(undefined)).toBe(false);
    expect(isHttpErrorNotified("failed")).toBe(false);
    expect(isHttpErrorNotified({ message: "failed" })).toBe(false);
  });
});
