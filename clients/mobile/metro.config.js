const path = require("path");
const { getDefaultConfig } = require("expo/metro-config");

const config = getDefaultConfig(__dirname);
const assetRegistry = path.resolve(
  __dirname,
  "node_modules/react-native/Libraries/Image/AssetRegistry.js"
);

config.transformer = {
  ...config.transformer,
  assetRegistryPath: assetRegistry
};

const defaultResolve = config.resolver.resolveRequest;
config.resolver.resolveRequest = (context, moduleName, platform) => {
  if (
    moduleName === "react-native/asset-registry" ||
    moduleName === "react-native/src/asset-registry"
  ) {
    return { type: "sourceFile", filePath: assetRegistry };
  }
  if (typeof defaultResolve === "function") {
    return defaultResolve(context, moduleName, platform);
  }
  return context.resolveRequest(context, moduleName, platform);
};

module.exports = config;
