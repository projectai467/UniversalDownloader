import { env } from "../config/env.js";
import type { PlatformId } from "../types/api.js";

export interface MetadataRecord {
  status: "available";
  title: string | null;
  thumbnailUrl: string | null;
  durationSeconds: number | null;
}

export interface MetadataRepository {
  inspect(url: URL, platform: PlatformId): Promise<MetadataRecord | null>;
}

export class DisabledMetadataRepository implements MetadataRepository {
  async inspect(_url: URL, _platform: PlatformId): Promise<null> {
    void _url;
    void _platform;
    return null;
  }
}

type OEmbedPayload = { title?: unknown; thumbnail_url?: unknown };

const oEmbedEndpoint = (platform: PlatformId, url: URL): URL | null => {
  const endpoint = platform === "youtube"
    ? new URL("https://www.youtube.com/oembed")
    : platform === "vimeo"
      ? new URL("https://vimeo.com/api/oembed.json")
      : platform === "dailymotion"
        ? new URL("https://www.dailymotion.com/services/oembed")
        : null;
  if (!endpoint) return null;
  endpoint.searchParams.set("url", url.toString());
  endpoint.searchParams.set("format", "json");
  return endpoint;
};

const safeString = (value: unknown): string | null => typeof value === "string" && value.length <= 512 ? value : null;

/** Public oEmbed metadata only. It never requests media URLs or authenticated resources. */
export class PublicOEmbedMetadataRepository implements MetadataRepository {
  async inspect(url: URL, platform: PlatformId): Promise<MetadataRecord | null> {
    if (!env.METADATA_FETCH_ENABLED) return null;
    const endpoint = oEmbedEndpoint(platform, url);
    if (!endpoint) return null;

    const controller = new AbortController();
    const timeout = setTimeout(() => controller.abort(), env.METADATA_TIMEOUT_MS);
    try {
      const response = await fetch(endpoint, { signal: controller.signal, redirect: "error", headers: { accept: "application/json" } });
      if (!response.ok) return null;
      const payload = await response.json() as OEmbedPayload;
      return {
        status: "available",
        title: safeString(payload.title),
        thumbnailUrl: safeString(payload.thumbnail_url),
        durationSeconds: null,
      };
    } catch {
      return null;
    } finally {
      clearTimeout(timeout);
    }
  }
}

export const createMetadataRepository = (): MetadataRepository => {
  if (env.METADATA_FETCH_ENABLED) return new PublicOEmbedMetadataRepository();
  return new DisabledMetadataRepository();
};
