import type { RequestHandler } from "express";
import { InspectService } from "../services/inspect.service.js";

export const inspectController = (service: InspectService): RequestHandler => async (request, response, next) => {
  try {
    const result = await service.inspect(request.body.url as string);
    response.status(200).json(result);
  } catch (error) {
    next(error);
  }
};
