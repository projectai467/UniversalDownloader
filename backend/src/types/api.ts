export type PlatformId = "youtube" | "vimeo" | "dailymotion" | "twitch" | "tiktok" | "instagram" | "facebook" | "twitter" | "telegram" | "direct" | "unknown";

export interface PlatformDescriptor {
  id: PlatformId;
  name: string;
  domains: string[];
  enabled: boolean;
  supportsInspection: boolean;
  supportsDownload: boolean;
}

export interface CapabilityDescriptor {
  platform: PlatformId;
  inspection: boolean;
  metadata: boolean;
  download: boolean;
  formats: boolean;
  qualitySelection: boolean;
  note: string;
}

export interface InspectResult {
  normalizedUrl: string;
  platform: PlatformId;
  platformName: string;
  valid: boolean;
  downloadAvailable: boolean;
  metadata: {
    status: "not_available" | "available";
    title: string | null;
    thumbnailUrl: string | null;
    durationSeconds: number | null;
  };
  formats: FormatDescriptor[];
  note: string;
  capabilities: CapabilityDescriptor;
}

export interface FormatDescriptor {
  id: string;
  container: string;
  mimeType: string;
  quality: string;
  sizeBytes: number | null;
}
