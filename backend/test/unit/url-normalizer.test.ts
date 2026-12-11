import { describe, expect, it } from "vitest";
import { URLNormalizer } from "../../src/services/url-normalizer.js";

describe("URLNormalizer", () => {
  it("rejects malformed or oversized hostnames", () => {
    const normalizer = new URLNormalizer();
    expect(() => normalizer.parse("https://bad..host/video.mp4")).toThrowError();
    expect(() => normalizer.parse(`https://${"a".repeat(254)}.example/video.mp4`)).toThrowError();
  });
});
