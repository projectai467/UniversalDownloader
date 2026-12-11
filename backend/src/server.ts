import { createApp } from "./app.js";
import { env } from "./config/env.js";
import { logger } from "./config/logger.js";
import { readFileSync } from "node:fs";
import https from "node:https";

const app = createApp();
const server = env.NODE_ENV === "production"
  ? https.createServer({ cert: readFileSync(env.TLS_CERT_PATH!), key: readFileSync(env.TLS_KEY_PATH!) }, app).listen(env.PORT, env.HOST, onStarted)
  : app.listen(env.PORT, env.HOST, onStarted);

function onStarted() {
  logger.info({ host: env.HOST, port: env.PORT, environment: env.NODE_ENV }, "Backend server started");
}

const shutdown = (signal: string) => {
  logger.info({ signal }, "Shutdown requested");
  server.close((error) => {
    if (error) {
      logger.error({ err: error }, "Graceful shutdown failed");
      process.exitCode = 1;
    }
  });
};

process.once("SIGINT", () => shutdown("SIGINT"));
process.once("SIGTERM", () => shutdown("SIGTERM"));
