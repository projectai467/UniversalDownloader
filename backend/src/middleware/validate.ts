import type { RequestHandler } from "express";
import { z } from "zod";

export const validate = (schema: z.ZodType<{ body: unknown }>): RequestHandler => (request, _response, next) => {
  const result = schema.safeParse({ body: request.body, params: request.params, query: request.query });
  if (!result.success) {
    next(result.error);
    return;
  }
  request.body = result.data.body;
  next();
};
