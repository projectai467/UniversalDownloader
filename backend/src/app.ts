import cors from "cors";
import express from "express";
import rateLimit from "express-rate-limit";
import helmet from "helmet";
import { env } from "./config/env.js";
import { errorHandler, notFoundHandler } from "./middleware/error-handler.js";
import { requestLogging } from "./middleware/request-logging.js";
import { requestTimeout } from "./middleware/request-timeout.js";
import { createApiRouter } from "./routes/index.js";

export const createApp = () => {
  const app = express();

  app.disable("x-powered-by");
  app.use(requestLogging);
  app.use(helmet());
  app.use(cors({ origin: env.corsOrigins }));
  app.use(express.json({ limit: "16kb" }));
  app.use(requestTimeout);
  app.use(rateLimit({ windowMs: env.RATE_LIMIT_WINDOW_MS, limit: env.RATE_LIMIT_MAX, standardHeaders: "draft-7", legacyHeaders: false }));
  app.use("/api/v1", createApiRouter());
  app.use(notFoundHandler);
  app.use(errorHandler);

  return app;
};
