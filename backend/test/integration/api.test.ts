import request from "supertest";
import { describe, expect, it } from "vitest";
import { createApp } from "../../src/app.js";

const app = createApp();

describe("API v1 integration", () => {
  it("GET /api/v1/health returns service readiness", async () => {
    const response = await request(app).get("/api/v1/health");
    expect(response.status).toBe(200);
    expect(response.body).toMatchObject({ status: "ok", service: "universal-downloader-backend" });
    expect(response.headers["x-request-id"]).toBeDefined();
  });

  it("GET /api/v1/platforms returns supported platform descriptors", async () => {
    const response = await request(app).get("/api/v1/platforms");
    expect(response.status).toBe(200);
    expect(response.body.platforms).toEqual(expect.arrayContaining([
      expect.objectContaining({ id: "youtube", enabled: true }),
      expect.objectContaining({ id: "vimeo", enabled: true }),
    ]));
  });

  it("GET /api/v1/capabilities returns capability declarations", async () => {
    const response = await request(app).get("/api/v1/capabilities");
    expect(response.status).toBe(200);
    expect(response.body.capabilities[0]).toEqual(expect.objectContaining({ inspection: true, formats: false }));
  });

  it("POST /api/v1/inspect validates and identifies an allowed URL", async () => {
    const response = await request(app).post("/api/v1/inspect").send({ url: "https://www.youtube.com/watch?v=abc#tracking" });
    expect(response.status).toBe(200);
    expect(response.body).toMatchObject({ valid: true, platform: "youtube", metadata: { status: "not_available" }, formats: [] });
    expect(response.body.downloadAvailable).toBe(false);
    expect(response.body.normalizedUrl).not.toContain("#tracking");
  });

  it("POST /api/v1/inspect rejects unsupported domains", async () => {
    const response = await request(app).post("/api/v1/inspect").send({ url: "https://example.com/video" });
    expect(response.status).toBe(422);
    expect(response.body.error.code).toBe("DOMAIN_NOT_ALLOWED");
  });

  it("POST /api/v1/inspect rejects malformed input", async () => {
    const response = await request(app).post("/api/v1/inspect").send({ url: "not-a-url" });
    expect(response.status).toBe(400);
    expect(response.body.error.code).toBe("INVALID_URL");
  });

  it("POST /api/v1/inspect rejects URL credentials and explicit ports", async () => {
    const credentials = await request(app).post("/api/v1/inspect").send({ url: "https://user:secret@youtube.com/video" });
    expect(credentials.status).toBe(400);
    expect(credentials.body.error.code).toBe("URL_CREDENTIALS_NOT_ALLOWED");

    const port = await request(app).post("/api/v1/inspect").send({ url: "https://youtube.com:8443/video" });
    expect(port.status).toBe(400);
    expect(port.body.error.code).toBe("URL_PORT_NOT_ALLOWED");
  });

  it("POST /api/v1/inspect rejects non-HTTPS URLs", async () => {
    const response = await request(app).post("/api/v1/inspect").send({ url: "http://youtube.com/video" });
    expect(response.status).toBe(400);
    expect(response.body.error.code).toBe("UNSUPPORTED_PROTOCOL");
  });

  it("rejects oversized JSON bodies", async () => {
    const response = await request(app).post("/api/v1/inspect").send({ url: "x".repeat(20_000) });
    expect(response.status).toBe(413);
    expect(response.body.error.code).toBe("REQUEST_TOO_LARGE");
  });

  it("returns the centralized not-found envelope", async () => {
    const response = await request(app).get("/api/v1/missing");
    expect(response.status).toBe(404);
    expect(response.body.error.code).toBe("ROUTE_NOT_FOUND");
  });
});
