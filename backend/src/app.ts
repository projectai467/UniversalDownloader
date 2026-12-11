import cors from "cors";
import express from "express";
import path from "node:path";
import rateLimit from "express-rate-limit";
import helmet from "helmet";
import { env } from "./config/env.js";
import { errorHandler, notFoundHandler } from "./middleware/error-handler.js";
import { requestLogging } from "./middleware/request-logging.js";
import { requestTimeout } from "./middleware/request-timeout.js";
import { createApiRouter } from "./routes/index.js";

const publicDir = path.resolve(process.cwd(), "public");

export const createApp = () => {
  const app = express();

  app.disable("x-powered-by");
  app.use(requestLogging);
  app.use(helmet({
    contentSecurityPolicy: {
      directives: {
        defaultSrc: ["'self'"],
        scriptSrc: ["'self'"],
        styleSrc: ["'self'", "'unsafe-inline'"],
        imgSrc: ["'self'", "data:", "https:"],
        connectSrc: ["'self'"],
        objectSrc: ["'none'"],
        frameAncestors: ["'self'"],
        baseUri: ["'self'"],
        formAction: ["'self'"],
        // Development is served over plain HTTP on the LAN; forcing HTTPS
        // upgrades would break every stylesheet and script request.
        upgradeInsecureRequests: env.NODE_ENV === "production" ? [] : null,
      },
    },
  }));
  app.use(cors({ origin: env.corsOrigins }));
  app.use(express.json({ limit: "16kb" }));
  app.use(requestTimeout);
  app.use(express.static(publicDir, { index: "index.html" }));
  app.use(rateLimit({ windowMs: env.RATE_LIMIT_WINDOW_MS, limit: env.RATE_LIMIT_MAX, standardHeaders: "draft-7", legacyHeaders: false }));
  app.use("/api/v1", createApiRouter());
  app.use(notFoundHandler);
  app.use(errorHandler);

  return app;
};
