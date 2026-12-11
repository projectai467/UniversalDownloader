import { MetadataAdapter } from "./adapters/metadata.adapter.js";
import { createMetadataRepository } from "./repositories/metadata.repository.js";
import { PlatformRepository } from "./repositories/platform.repository.js";
import { InspectService } from "./services/inspect.service.js";
import { PlatformService } from "./services/platform.service.js";
import { UrlService } from "./services/url.service.js";

export const createContainer = () => {
  const platformRepository = new PlatformRepository();
  const urlService = new UrlService();
  const metadataAdapter = new MetadataAdapter(createMetadataRepository());

  return {
    platformService: new PlatformService(platformRepository),
    inspectService: new InspectService(urlService, metadataAdapter),
  };
};
