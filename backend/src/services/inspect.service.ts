import { MetadataAdapter } from "../adapters/metadata.adapter.js";
import { getPlatform, CapabilityResolver } from "../config/platforms.js";
import type { InspectResult } from "../types/api.js";
import { UrlService } from "./url.service.js";

export class InspectService {
  constructor(
    private readonly urlService: UrlService,
    private readonly metadataAdapter: MetadataAdapter,
  ) {}
  private readonly capabilityResolver = new CapabilityResolver();

  async inspect(rawUrl: string): Promise<InspectResult> {
    const { url, platform } = await this.urlService.validateAndNormalize(rawUrl);
    const descriptor = getPlatform(platform);
    const metadata = await this.metadataAdapter.inspect(url, platform);

    return {
      normalizedUrl: url.toString(),
      platform,
      platformName: descriptor?.name ?? "Unknown platform",
      valid: true,
      downloadAvailable: this.capabilityResolver.resolve(platform).download,
      metadata: metadata ?? {
        status: "not_available",
        title: null,
        thumbnailUrl: null,
        durationSeconds: null,
      },
      formats: platform === "direct"
        ? [{
          id: "direct-source",
          container: url.pathname.split(".").pop()?.toLowerCase() ?? "video",
          mimeType: url.pathname.toLowerCase().endsWith(".webm") ? "video/webm" : url.pathname.toLowerCase().endsWith(".mov") || url.pathname.toLowerCase().endsWith(".m4v") ? "video/quicktime" : "video/mp4",
          quality: "source",
          sizeBytes: null,
        }]
        : [],
      capabilities: this.capabilityResolver.resolve(platform),
      note: "Inspection is limited to supported public URLs. DRM, login, paywall, and access-control bypass are not performed.",
    };
  }
}
