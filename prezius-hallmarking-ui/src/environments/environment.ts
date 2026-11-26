import { QdAppSetup, QdLogLevel, QdAuthConfigServerSide } from '@quadrel-enterprise-ui/auth';
import { QdAppEnvironment } from '@quadrel-enterprise-ui/framework';

export enum LogLevel {
  None = 0,
  Debug = 1,
  Warn = 2,
  Error = 3
}

export const appSetup: QdAppSetup = {
  production: false,
  serviceEndpoint: 'http://localhost:8083/prezius-hallmarking/'
};

export const backendServiceEndpointWithoutTrailingSlash: string = 'http://localhost:8083/prezius-hallmarking';

export const authConfig: QdAuthConfigServerSide = {
  configPathSegment: 'api/configuration',
  clientId: 'prezius-hallmarking-ui',
  systemName: 'prezius',
  logLevel: QdLogLevel.None,
  renewUserInfoAfterTokenRenew: true,
  silentRenew: true,
  silentRenewUrl: `${window.location.origin}/prezius-hallmarking/assets/auth/silent-renew.html`,
  useAutoLogin: true
};

export const appEnvironment: QdAppEnvironment = {
  production: appSetup.production,
  BACKEND_SERVICE_API: appSetup.serviceEndpoint,
  CONFIGURATION_PATH: authConfig.configPathSegment
}

export const serviceBaseURLs = {
  hallmarking: `http://localhost:4202/prezius-hallmarking/`,
  billing: `http://localhost:4203/prezius-billing/`,
  validation: `http://localhost:4201/prezius-validation/`,
  order: `http://localhost:4200/prezius-order/`
}
