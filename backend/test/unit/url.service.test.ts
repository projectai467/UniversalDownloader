import { describe, expect, it } from "vitest";
import { UrlService, isPrivateAddress } from "../../src/services/url.service.js";
import { URLNormalizer } from "../../src/services/url-normalizer.js";
import { platformRegistry } from "../../src/adapters/platform.js";

describe("UrlService", () => {
  const service = new UrlService();

  it("identifies supported platforms", () => {
    expect(service.identifyPlatform("www.tiktok.com")).toBe("tiktok");
    expect(service.identifyPlatform("instagram.com")).toBe("instagram");
    expect(service.identifyPlatform("www.youtube.com")).toBe("youtube");
    expect(service.identifyPlatform("www.facebook.com")).toBe("facebook");
    expect(service.identifyPlatform("x.com")).toBe("twitter");
    expect(service.identifyPlatform("t.me")).toBe("telegram");
    expect(service.identifyPlatform("player.vimeo.com")).toBe("vimeo");
    expect(service.identifyPlatform("unknown.example")).toBe("unknown");
  });

  it("recognizes private IPv4 and IPv6 addresses", () => {
    expect(isPrivateAddress("127.0.0.1")).toBe(true);
    expect(isPrivateAddress("192.168.1.5")).toBe(true);
    expect(isPrivateAddress("::1")).toBe(true);
    expect(isPrivateAddress("8.8.8.8")).toBe(false);
  });

  it("has an adapter for every Phase 4 target and direct video URLs", () => {
    const urls = [
      ["tiktok", "https://www.tiktok.com/@creator/video/1"],
      ["instagram", "https://www.instagram.com/reel/1/"],
      ["youtube", "https://youtu.be/abc"],
      ["facebook", "https://www.facebook.com/watch/?v=1"],
      ["twitter", "https://x.com/user/status/1"],
      ["telegram", "https://t.me/channel/1"],
      ["direct", "https://cdn.example.test/video.mp4"],
    ] as const;
    for (const [id, value] of urls) expect(platformRegistry.find(new URL(value))?.id).toBe(id);
  });

  it("normalizes protocol, host, and tracking fragment", () => {
    const url = new URLNormalizer().parse("https://WWW.YouTube.com/watch?v=1#tracking");
    expect(url.hostname).toBe("youtube.com");
    expect(url.hash).toBe("");
  });
});
