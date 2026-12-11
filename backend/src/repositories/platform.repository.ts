import { capabilities, platforms } from "../config/platforms.js";

export class PlatformRepository {
  listPlatforms() {
    return platforms;
  }

  listCapabilities() {
    return capabilities;
  }
}

