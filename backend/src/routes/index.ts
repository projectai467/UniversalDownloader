import { Router } from "express";
import { createContainer } from "../container.js";
import { capabilitiesController, platformController } from "../controllers/platform.controller.js";
import { inspectController } from "../controllers/inspect.controller.js";
import { validate } from "../middleware/validate.js";
import { inspectRequestSchema } from "../validators/inspect.validator.js";
import { healthRouter } from "./health.js";

export const createApiRouter = () => {
  const router = Router();
  const container = createContainer();
  router.use("/health", healthRouter);
  router.get("/platforms", platformController(container.platformService));
  router.get("/capabilities", capabilitiesController(container.platformService));
  router.post("/inspect", validate(inspectRequestSchema), inspectController(container.inspectService));
  return router;
};
