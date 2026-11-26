import {QdAuthorizationService, QdAuthenticationService, QdClaims, QdConfigService, QdAuthConfigState} from '@quadrel-enterprise-ui/auth';
import {of, Observable} from 'rxjs';
import {FormBuilder} from '@angular/forms';
import {QdDialogAuthSessionEndService} from '@quadrel-enterprise-ui/framework';
import {Router} from '@angular/router';
import {ServiceUrlsService} from '../service/service-urls.service';
import {TranslateLoader} from '@ngx-translate/core';

export class FakeTranslateLoader implements TranslateLoader {
  getTranslation(): Observable<Record<string, string>> {
    return of({});
  }
}

export const mockAuthorizationService: Partial<QdAuthorizationService> = {
  hasRole: jest.fn(),
  hasRoleForAllPartners: () => of(false)
}

export const mockQdFormBuilder = {
  group: jest.fn().mockImplementation((config: Record<string, any>) => {
    const angularFb = new FormBuilder();
    const cleanConfig: Record<string, any> = {};
    for (const key in config) {
      const val = config[key];
      if (Array.isArray(val)) {
        cleanConfig[key] = Array.isArray(val[0]) ? val : val[0];
      } else {
        cleanConfig[key] = val;
      }
    }
    return angularFb.group(cleanConfig);
  })
};

export const fakeAuthenticationService: Partial<QdAuthenticationService> = {
  registerBeforeSessionLogoutHandler: (): void => {
  },
  getClaims(): Observable<QdClaims> {
    return of();
  }
};

export const fakeLogoutHandler = () => of();

export const fakeAuthSupportService: Partial<QdDialogAuthSessionEndService> = {
  getLogoutHandler: () => fakeLogoutHandler
};

export const fakeConfigService: Partial<QdConfigService> = {
  get config$(): Observable<QdAuthConfigState> {
    return of({} as QdAuthConfigState);
  }
};

export const fakeServiceUrlService: Partial<ServiceUrlsService> = {
  getServiceUrls: jest.fn().mockReturnValue(of({
    preziusRegisterServiceBaseUrl: 'http://localhost:4290/prezius-register/',
    preziusApplicationServiceBaseUrl: 'http://localhost:4297/prezius-application/',
    preziusMatchmakingServiceBaseUrl: 'http://localhost:4221/prezius-matchmaking/',
    preziusBillingServiceBaseUrl: 'http://localhost:4203/prezius-billing/',
    preziusOrderServiceBaseUrl: 'http://localhost:4200/prezius-order/',
    preziusAnalysisServiceBaseUrl: 'http://localhost:4269/prezius-analysis/',
    preziusReportingServiceBaseUrl: 'http://localhost:4206/prezius-reporting/',
    preziusAuditServiceBaseUrl: 'http://localhost:4265/prezius-audit/'
  }))
};

export const mockRouter: Partial<Router> = {
  navigate: jest.fn()
};

