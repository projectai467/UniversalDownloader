import { PlatformRepository } from "../repositories/platform.repository.js";

export class PlatformService {
  constructor(private readonly repository: PlatformRepository) {}

  listPlatforms() {
    return this.repository.listPlatforms();
  }

  listCapabilities() {
    return this.repository.listCapabilities();
  }
}

