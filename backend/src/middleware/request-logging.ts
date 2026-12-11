import type { RequestHandler } from "express";
import { randomUUID } from "node:crypto";
import { logger } from "../config/logger.js";

export const requestLogging: RequestHandler = (request, response, next) => {
  const requestId = request.header("x-request-id") ?? randomUUID();
  response.setHeader("x-request-id", requestId);
  const startedAt = process.hrtime.bigint();
  response.on("finish", () => {
    const durationMs = Number(process.hrtime.bigint() - startedAt) / 1_000_000;
    logger.info({ requestId, method: request.method, path: request.originalUrl, statusCode: response.statusCode, durationMs: Math.round(durationMs * 100) / 100 }, "HTTP request completed");
  });
  next();
};
