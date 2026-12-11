import type { RequestHandler } from "express";
import { PlatformService } from "../services/platform.service.js";

export const platformController = (service: PlatformService): RequestHandler => (_request, response) => {
  response.status(200).json({ platforms: service.listPlatforms() });
};

export const capabilitiesController = (service: PlatformService): RequestHandler => (_request, response) => {
  response.status(200).json({ capabilities: service.listCapabilities() });
};

