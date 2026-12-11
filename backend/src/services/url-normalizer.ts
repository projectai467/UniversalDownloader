import { AppError } from "../types/errors.js";

export class URLNormalizer {
  parse(rawUrl: string): URL {
    let url: URL;
    try {
      url = new URL(rawUrl.trim());
    } catch {
      throw new AppError(400, "INVALID_URL", "The provided URL is not valid");
    }

    if (url.protocol !== "https:") {
      throw new AppError(400, "UNSUPPORTED_PROTOCOL", "Only HTTPS URLs are accepted");
    }
    if (url.username || url.password || url.port) {
      throw new AppError(
        400,
        url.port ? "URL_PORT_NOT_ALLOWED" : "URL_CREDENTIALS_NOT_ALLOWED",
        url.port ? "URLs with explicit ports are not accepted" : "URLs containing credentials are not accepted",
      );
    }

    url.hostname = url.hostname.toLowerCase().replace(/^www\./, "");
    if (url.hostname.length > 253 || url.hostname.includes("..")) {
      throw new AppError(400, "INVALID_URL", "The provided URL hostname is invalid");
    }
    url.hash = "";
    return url;
  }
}
