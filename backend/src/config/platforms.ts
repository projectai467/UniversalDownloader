import { platformRegistry } from "../adapters/platform.js";
import type { CapabilityDescriptor, PlatformDescriptor, PlatformId } from "../types/api.js";
import { env } from "./env.js";

const isAllowed = (domain: string) => env.allowedDomains.some((allowed) => domain === allowed || domain.endsWith(`.${allowed}`));

export const platforms: PlatformDescriptor[] = platformRegistry.adapters.map((adapter) => ({
  id: adapter.id,
  name: adapter.name,
  domains: [...adapter.domains],
  enabled: adapter.id === "direct" ? env.directVideoDomains.length > 0 : adapter.domains.some(isAllowed),
  supportsInspection: adapter.id === "direct" ? env.directVideoDomains.length > 0 : adapter.domains.some(isAllowed),
  supportsDownload: adapter.id === "direct" && env.directVideoDomains.length > 0,
}));

export class CapabilityResolver {
  resolve(platform: PlatformId): CapabilityDescriptor {
    const metadata = env.METADATA_FETCH_ENABLED && ["youtube", "vimeo", "dailymotion"].includes(platform);
    const download = platform === "direct" && env.directVideoDomains.length > 0;
    return { platform, inspection: platform !== "unknown", metadata, download, formats: download, qualitySelection: false,
      note: download ? "Direct media download is available only from the configured host allowlist." : metadata ? "Public oEmbed metadata may be available. Download is not available." : "Metadata and download are not available for this platform." };
  }
}

const resolver = new CapabilityResolver();
export const capabilities = platforms.map((platform) => resolver.resolve(platform.id));
export const getPlatform = (id: PlatformId) => platforms.find((platform) => platform.id === id);
