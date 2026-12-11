import { z } from "zod";

export const inspectRequestSchema = z.object({
  body: z.object({
    url: z.string().trim().min(1).max(2048),
  }),
});

export type InspectRequest = z.infer<typeof inspectRequestSchema>["body"];
