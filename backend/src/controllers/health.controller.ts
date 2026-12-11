import type { RequestHandler } from "express";
import { env } from "../config/env.js";

export const healthController: RequestHandler = (_request, response) => {
  response.status(200).json({
    status: "ok",
    service: "universal-downloader-backend",
    environment: env.NODE_ENV,
    timestamp: new Date().toISOString(),
  });
};

