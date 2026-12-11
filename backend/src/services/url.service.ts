import dns from "node:dns/promises";
import net from "node:net";
import { AppError } from "../types/errors.js";
import { env } from "../config/env.js";
import type { PlatformId } from "../types/api.js";
import { PlatformDetector } from "../adapters/platform.js";
import { URLNormalizer } from "./url-normalizer.js";

const privateIpv4 = (address: string) => {
  const octets = address.split(".").map(Number);
  const [first, second, third] = octets;
  return octets.length === 4 && first !== undefined && second !== undefined && third !== undefined && (
    first === 10 || first === 127 || first === 0 ||
    (first === 172 && second >= 16 && second <= 31) ||
    (first === 192 && second === 168) ||
    (first === 169 && second === 254)
  );
};

const privateIpv6 = (address: string) => {
  const normalized = address.toLowerCase();
  return normalized === "::1" || normalized === "::" || normalized.startsWith("fc") || normalized.startsWith("fd") || normalized.startsWith("fe80:") || normalized.startsWith("::ffff:10.") || normalized.startsWith("::ffff:127.") || normalized.startsWith("::ffff:192.168.") || normalized.startsWith("::ffff:169.254.");
};

export const isPrivateAddress = (address: string) => net.isIP(address) === 4 ? privateIpv4(address) : privateIpv6(address);

export class UrlService {
  private readonly detector = new PlatformDetector();
  private readonly normalizer = new URLNormalizer();
  async validateAndNormalize(rawUrl: string): Promise<{ url: URL; platform: PlatformId }> {
    const url = this.normalizer.parse(rawUrl);
    const hostname = url.hostname;
    const adapter = this.detector.detect(url);
    if (!adapter) throw new AppError(422, "DOMAIN_NOT_ALLOWED", "This platform is not supported");
    const allowed = env.allowedDomains.some((domain) => hostname === domain || hostname.endsWith(`.${domain}`));
    // Direct URLs may be classified but are never fetched; fetching requires a separate vetted adapter.
    if (adapter.id === "direct" && !env.directVideoDomains.some((domain) => hostname === domain || hostname.endsWith(`.${domain}`))) {
      throw new AppError(422, "DIRECT_DOMAIN_NOT_ALLOWED", "Direct video URLs require an explicitly configured host allowlist");
    }
    if (adapter.id !== "direct" && !allowed) throw new AppError(422, "DOMAIN_NOT_ALLOWED", "This platform is not supported");
    const platform = adapter.id;

    if (net.isIP(hostname) && isPrivateAddress(hostname)) {
      throw new AppError(422, "SSRF_BLOCKED", "Private and local network addresses are not allowed");
    }
    if (!net.isIP(hostname)) {
      let records;
      try {
        records = await dns.lookup(hostname, { all: true, verbatim: true });
      } catch {
        throw new AppError(422, "DOMAIN_UNRESOLVABLE", "The platform domain could not be resolved");
      }
      if (records.length === 0 || records.some((record) => isPrivateAddress(record.address))) {
        throw new AppError(422, "SSRF_BLOCKED", "The target resolves to a private or local network address");
      }
    }

    return { url, platform };
  }

  identifyPlatform(hostname: string): PlatformId {
    try { return this.detector.detect(new URL(`https://${hostname}`))?.id ?? "unknown"; }
    catch { return "unknown"; }
  }
}
