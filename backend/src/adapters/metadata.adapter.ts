import type { MetadataRepository } from "../repositories/metadata.repository.js";
import type { PlatformId } from "../types/api.js";

export interface MetadataProvider {
  inspect(url: URL, platform: PlatformId): Promise<import("../repositories/metadata.repository.js").MetadataRecord | null>;
}

export class MetadataAdapter implements MetadataProvider {
  constructor(private readonly repository: MetadataRepository) {}

  inspect(url: URL, platform: PlatformId) {
    return this.repository.inspect(url, platform);
  }
}
