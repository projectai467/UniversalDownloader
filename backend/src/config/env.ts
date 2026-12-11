import "dotenv/config";
import { z } from "zod";

const envSchema = z.object({
  NODE_ENV: z.enum(["development", "test", "production"]).default("development"),
  PORT: z.coerce.number().int().min(1).max(65535).default(3000),
  HOST: z.string().default("0.0.0.0"),
  LOG_LEVEL: z.enum(["fatal", "error", "warn", "info", "debug", "trace"]).default("info"),
  CORS_ORIGINS: z.string().default("http://localhost:3000"),
  RATE_LIMIT_WINDOW_MS: z.coerce.number().int().positive().default(900_000),
  RATE_LIMIT_MAX: z.coerce.number().int().positive().default(100),
  REQUEST_TIMEOUT_MS: z.coerce.number().int().min(100).max(120_000).default(10_000),
  ALLOWED_DOMAINS: z.string().default("tiktok.com,instagram.com,youtube.com,youtu.be,facebook.com,fb.watch,fb.com,x.com,twitter.com,t.me,telegram.me,telegram.org,vimeo.com,dailymotion.com,twitch.tv"),
  DIRECT_VIDEO_DOMAINS: z.string().default(""),
  METADATA_FETCH_ENABLED: z.enum(["true", "false"]).default("false").transform((value) => value === "true"),
  METADATA_TIMEOUT_MS: z.coerce.number().int().min(100).max(30_000).default(4_000),
  TLS_CERT_PATH: z.string().trim().optional(),
  TLS_KEY_PATH: z.string().trim().optional(),
});

const parsed = envSchema.safeParse(process.env);

if (!parsed.success) {
  console.error("Invalid environment configuration", parsed.error.flatten().fieldErrors);
  throw new Error("Invalid environment configuration");
}

if (parsed.data.NODE_ENV === "production" && (!parsed.data.TLS_CERT_PATH || !parsed.data.TLS_KEY_PATH)) {
  throw new Error("Production requires TLS_CERT_PATH and TLS_KEY_PATH");
}

if (parsed.data.NODE_ENV === "production" && parsed.data.CORS_ORIGINS.split(",").some((origin) => /localhost|10\.0\.2\.2|example\.invalid/.test(origin))) {
  throw new Error("Production CORS_ORIGINS cannot contain development or placeholder origins");
}

export const env = {
  ...parsed.data,
  corsOrigins: parsed.data.CORS_ORIGINS.split(",").map((origin) => origin.trim()).filter(Boolean),
  allowedDomains: parsed.data.ALLOWED_DOMAINS.split(",").map((domain) => domain.trim().toLowerCase()).filter(Boolean),
  directVideoDomains: parsed.data.DIRECT_VIDEO_DOMAINS.split(",").map((domain) => domain.trim().toLowerCase()).filter(Boolean),
};
