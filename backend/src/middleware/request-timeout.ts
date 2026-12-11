import type { RequestHandler } from "express";
import { env } from "../config/env.js";
import { AppError } from "../types/errors.js";

export const requestTimeout: RequestHandler = (_request, response, next) => {
  let finished = false;
  const timer = setTimeout(() => {
    if (!finished && !response.headersSent) {
      next(new AppError(408, "REQUEST_TIMEOUT", "The request timed out"));
    }
  }, env.REQUEST_TIMEOUT_MS);

  response.on("finish", () => {
    finished = true;
    clearTimeout(timer);
  });
  next();
};
