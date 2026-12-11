import type { PlatformId } from "../types/api.js";

export interface PlatformAdapter {
  readonly id: PlatformId;
  readonly name: string;
  readonly domains: readonly string[];
  matches(url: URL): boolean;
}

export class DomainPlatformAdapter implements PlatformAdapter {
  constructor(readonly id: PlatformId, readonly name: string, readonly domains: readonly string[]) {}

  matches(url: URL): boolean {
    const hostname = url.hostname.toLowerCase().replace(/\.$/, "");
    return this.domains.some((domain) => hostname === domain || hostname.endsWith(`.${domain}`));
  }
}

export class DirectVideoAdapter implements PlatformAdapter {
  readonly id = "direct" as const;
  readonly name = "Direct video";
  readonly domains: readonly string[] = [];
  matches(url: URL): boolean {
    return /\.(mp4|webm|mov|m4v)$/i.test(url.pathname);
  }
}

export class PlatformRegistry {
  constructor(readonly adapters: readonly PlatformAdapter[]) {}
  find(url: URL): PlatformAdapter | undefined {
    return this.adapters.find((adapter) => adapter.matches(url));
  }
}

export const platformRegistry = new PlatformRegistry([
  new DomainPlatformAdapter("tiktok", "TikTok", ["tiktok.com"]),
  new DomainPlatformAdapter("instagram", "Instagram", ["instagram.com"]),
  new DomainPlatformAdapter("youtube", "YouTube", ["youtube.com", "youtu.be"]),
  new DomainPlatformAdapter("facebook", "Facebook", ["facebook.com", "fb.watch", "fb.com"]),
  new DomainPlatformAdapter("twitter", "X / Twitter", ["x.com", "twitter.com"]),
  new DomainPlatformAdapter("telegram", "Telegram", ["t.me", "telegram.me", "telegram.org"]),
  new DomainPlatformAdapter("vimeo", "Vimeo", ["vimeo.com"]),
  new DomainPlatformAdapter("dailymotion", "Dailymotion", ["dailymotion.com"]),
  new DomainPlatformAdapter("twitch", "Twitch", ["twitch.tv"]),
  new DirectVideoAdapter(),
]);

export class PlatformDetector {
  constructor(private readonly registry: PlatformRegistry = platformRegistry) {}
  detect(url: URL): PlatformAdapter | undefined { return this.registry.find(url); }
}
