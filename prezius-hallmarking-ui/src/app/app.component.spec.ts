import { NO_ERRORS_SCHEMA } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { MemoizedSelector, Store } from '@ngrx/store';
import { provideMockStore, MockStore } from '@ngrx/store/testing';
import { TranslateModule } from '@ngx-translate/core';
import { firstValueFrom, of } from 'rxjs';
import { AppComponent } from './app.component';
import { QdAuthenticationService, QdClaims, QdConfigService } from '@quadrel-enterprise-ui/auth';
import { QdDialogAuthSessionEndService, QdShellConfig } from '@quadrel-enterprise-ui/framework';
import { ServiceUrlsService } from './service/service-urls.service';
import { Router } from '@angular/router';
import {
  fakeAuthSupportService,
  fakeAuthenticationService,
  fakeConfigService,
  fakeServiceUrlService,
  mockRouter
} from './test/service-mocks';
import { FeatureFlags } from './models/enums/FeatureFlags';
import { APP_BROWSER_LOCATION } from './shared/browser-location';
import { AppState } from './shared/store/reducers/app.reducer';
import { featureFlagsSelector } from './shared/store/selectors/feature-flags.selector';

const enabledFeatureFlags: FeatureFlags = {
  PREZIUS_3_0: true
};

const disabledFeatureFlags: FeatureFlags = {
  PREZIUS_3_0: false
};

let browserLocation: { href: string };

const buildProviders = () => {
  browserLocation = { href: '' };
  return [
    { provide: QdDialogAuthSessionEndService, useValue: fakeAuthSupportService },
    { provide: QdAuthenticationService, useValue: fakeAuthenticationService },
    { provide: ServiceUrlsService, useValue: fakeServiceUrlService },
    { provide: QdConfigService, useValue: fakeConfigService },
    { provide: Router, useValue: mockRouter },
    { provide: APP_BROWSER_LOCATION, useValue: browserLocation }
  ];
};

describe('AppComponent', (): void => {
  let component: AppComponent;
  let fixture: ComponentFixture<AppComponent>;
  let authenticationService: QdAuthenticationService;
  let store: MockStore<AppState>;

  beforeEach(async (): Promise<void> => {
    await TestBed.configureTestingModule({
      declarations: [AppComponent],
      imports: [TranslateModule.forRoot()],
      providers: [...buildProviders(), provideMockStore()],
      schemas: [NO_ERRORS_SCHEMA]
    }).compileComponents();

    authenticationService = TestBed.inject(QdAuthenticationService);
    store = TestBed.inject(Store) as MockStore<AppState>;
    store.overrideSelector(featureFlagsSelector, enabledFeatureFlags);
    store.refreshState();
  });

  beforeEach((): void => {
    fixture = TestBed.createComponent(AppComponent);
    component = fixture.componentInstance;
  });

  it('should create the app', (): void => {
    expect(component).toBeTruthy();
  });


  it('should show always preziusInfo', async (): Promise<void> => {
    jest
      .spyOn(authenticationService, 'getClaims')
      .mockReturnValue(of({ userroles: [], bproles: {} } as unknown as QdClaims));

    fixture.detectChanges();

    const config = await firstValueFrom(component.shellConfig$);

    expect(config.navigation).toHaveLength(1);
    expect(config.navigation?.[0].i18n).toBe('i18n.navigation.preziusInfo');
    expect(config.navigation?.[0].icon).toBe('circleInfo');
  });

  it('should show Reporting for EMK with prezius_@reporting_#read role', async (): Promise<void> => {
    jest
      .spyOn(authenticationService, 'getClaims')
      .mockReturnValue(of({ userroles: ['prezius_@reporting_#read'], bproles: {} } as unknown as QdClaims));

    fixture.detectChanges();

    const config = await firstValueFrom(component.shellConfig$);
    const reportingItem = config.navigation?.find(n => n.i18n === 'i18n.navigation.reporting');

    expect(reportingItem).toBeTruthy();
    expect(reportingItem?.icon).toBe('analytics');
  });

  it('should show Order for GP with prezius_@order_#read role in bproles', async (): Promise<void> => {
    jest
      .spyOn(authenticationService, 'getClaims')
      .mockReturnValue(of({ userroles: [], bproles: { bp1: ['prezius_@order_#read'] } } as unknown as QdClaims));

    fixture.detectChanges();

    const config = await firstValueFrom(component.shellConfig$);
    const orderItem = config.navigation?.find(n => n.i18n === 'i18n.navigation.orders');

    expect(orderItem).toBeTruthy();
    expect(orderItem?.icon).toBe('cube');
  });

  it('should show Order for EMK with prezius_@order_#read role', async (): Promise<void> => {
    jest
      .spyOn(authenticationService, 'getClaims')
      .mockReturnValue(of({ userroles: ['prezius_@order_#read'], bproles: {} } as unknown as QdClaims));

    fixture.detectChanges();

    const config = await firstValueFrom(component.shellConfig$);
    const orderItem = config.navigation?.find(n => n.i18n === 'i18n.navigation.orders');

    expect(orderItem).toBeTruthy();
    expect(orderItem?.icon).toBe('cube');
  });

  it('should show Application for EMK with prezius_@marklicence-application_#read role', async (): Promise<void> => {
    jest
      .spyOn(authenticationService, 'getClaims')
      .mockReturnValue(
        of({ userroles: ['prezius_@marklicence-application_#read'], bproles: {} } as unknown as QdClaims)
      );

    fixture.detectChanges();

    const config = await firstValueFrom(component.shellConfig$);
    const appItem = config.navigation?.find(n => n.i18n === 'i18n.navigation.application');

    expect(appItem).toBeTruthy();
    expect(appItem?.icon).toBe('licenseDraft');
  });

  it('should show Application for EMK with prezius_@agreement-application_#read role (OR condition)', async (): Promise<void> => {
    jest
      .spyOn(authenticationService, 'getClaims')
      .mockReturnValue(of({ userroles: ['prezius_@agreement-application_#read'], bproles: {} } as unknown as QdClaims));

    fixture.detectChanges();

    const config = await firstValueFrom(component.shellConfig$);

    expect(config.navigation?.some(n => n.i18n === 'i18n.navigation.application')).toBeTruthy();
  });

  it('should show Application for GP with prezius_@application_#read role', async (): Promise<void> => {
    jest
      .spyOn(authenticationService, 'getClaims')
      .mockReturnValue(of({ userroles: [], bproles: { bp1: ['prezius_@application_#read'] } } as unknown as QdClaims));

    fixture.detectChanges();

    const config = await firstValueFrom(component.shellConfig$);
    const appItem = config.navigation?.find(n => n.i18n === 'i18n.navigation.application');

    expect(appItem).toBeTruthy();
    expect(appItem?.icon).toBe('licenseDraft');
  });

  it('should show Billing for GP with prezius_@billing_#read role', async (): Promise<void> => {
    jest
      .spyOn(authenticationService, 'getClaims')
      .mockReturnValue(of({ userroles: [], bproles: { bp1: ['prezius_@billing_#read'] } } as unknown as QdClaims));

    fixture.detectChanges();

    const config = await firstValueFrom(component.shellConfig$);
    const appItem = config.navigation?.find(n => n.i18n === 'i18n.navigation.invoices');

    expect(appItem).toBeTruthy();
    expect(appItem?.icon).toBe('fileText');
  });

  it('should show Billing for EMK with prezius_@billing_#read role', async (): Promise<void> => {
    jest
      .spyOn(authenticationService, 'getClaims')
      .mockReturnValue(of({ userroles: ['prezius_@billing_#read'], bproles: {} } as unknown as QdClaims));

    fixture.detectChanges();

    const config = await firstValueFrom(component.shellConfig$);
    const appItem = config.navigation?.find(n => n.i18n === 'i18n.navigation.invoices');

    expect(appItem).toBeTruthy();
    expect(appItem?.icon).toBe('fileText');
  });

  it('should show Matchmaking only for EMK with prezius_@bpmatching_#read role', async (): Promise<void> => {
    jest
      .spyOn(authenticationService, 'getClaims')
      .mockReturnValue(of({ userroles: ['prezius_@bpmatching_#read'], bproles: {} } as unknown as QdClaims));

    fixture.detectChanges();

    const config = await firstValueFrom(component.shellConfig$);
    const matchItem = config.navigation?.find(n => n.i18n === 'i18n.navigation.matchmaking');

    expect(matchItem).toBeTruthy();
    expect(matchItem?.icon).toBe('circleArrow');
  });

  it('should not show Matchmaking for GP-only (prezius_@bpmatching_#read only in bproles)', async (): Promise<void> => {
    jest
      .spyOn(authenticationService, 'getClaims')
      .mockReturnValue(of({ userroles: [], bproles: { bp1: ['prezius_@bpmatching_#read'] } } as unknown as QdClaims));

    fixture.detectChanges();

    const config = await firstValueFrom(component.shellConfig$);

    expect(config.navigation?.some(n => n.i18n === 'i18n.navigation.matchmaking')).toBeFalsy();
  });

  it('should show Analysis only for EMK with prezius_@analysis_#read role', async (): Promise<void> => {
    jest
      .spyOn(authenticationService, 'getClaims')
      .mockReturnValue(of({ userroles: ['prezius_@analysis_#read'], bproles: {} } as unknown as QdClaims));

    fixture.detectChanges();

    const config = await firstValueFrom(component.shellConfig$);
    const analysisItem = config.navigation?.find(n => n.i18n === 'i18n.navigation.protocols');

    expect(analysisItem).toBeTruthy();
    expect(analysisItem?.icon).toBe('task');
  });

  it('should show Audit for prezius_@auditcase_#read role in userroles', async (): Promise<void> => {
    jest
      .spyOn(authenticationService, 'getClaims')
      .mockReturnValue(of({ userroles: ['prezius_@auditcase_#read'], bproles: {} } as unknown as QdClaims));

    fixture.detectChanges();

    const config = await firstValueFrom(component.shellConfig$);
    const auditItem = config.navigation?.find(n => n.i18n === 'i18n.navigation.audit');

    expect(auditItem).toBeTruthy();
    expect(auditItem?.icon).toBe('eye');
  });

  it('should show Audit for prezius_@auditcase_#read role in bproles', async (): Promise<void> => {
    jest
      .spyOn(authenticationService, 'getClaims')
      .mockReturnValue(
        of({ userroles: [], bproles: { bp1: ['prezius_@auditcase_#read'] } } as unknown as QdClaims)
      );

    fixture.detectChanges();

    const config = await firstValueFrom(component.shellConfig$);
    const auditItem = config.navigation?.find(n => n.i18n === 'i18n.navigation.audit');

    expect(auditItem).toBeTruthy();
    expect(auditItem?.icon).toBe('eye');
  });

  it('should not show Audit without auditcase role', async (): Promise<void> => {
    jest
      .spyOn(authenticationService, 'getClaims')
      .mockReturnValue(of({ userroles: [], bproles: {} } as unknown as QdClaims));

    fixture.detectChanges();

    const config = await firstValueFrom(component.shellConfig$);

    expect(config.navigation?.some(n => n.i18n === 'i18n.navigation.audit')).toBeFalsy();
  });

  it('should not show Reporting and Analysis for GP-only', async (): Promise<void> => {
    jest
      .spyOn(authenticationService, 'getClaims')
      .mockReturnValue(
        of({
          userroles: [],
          bproles: { bp1: ['prezius_@reporting_#read', 'prezius_@analysis_#read'] }
        } as unknown as QdClaims)
      );

    fixture.detectChanges();

    const config = await firstValueFrom(component.shellConfig$);

    expect(config.navigation?.some(n => n.i18n === 'i18n.navigation.reporting')).toBeFalsy();
    expect(config.navigation?.some(n => n.i18n === 'i18n.navigation.protocols')).toBeFalsy();
  });

  it('should show all 7 items for EMK with all roles present', (done: jest.DoneCallback): void => {
    jest
      .spyOn(authenticationService, 'getClaims')
      .mockReturnValue(
        of({
          userroles: [
            'prezius_@marklicence-application_#read',
            'prezius_@bpmatching_#read',
            'prezius_@billing_#read',
            'prezius_@reporting_#read',
            'prezius_@order_#read',
            'prezius_@analysis_#read'
          ],
          bproles: {bp1: []}
        } as unknown as QdClaims)
      );

    component.ngOnInit();

    component.shellConfig$.subscribe((config: QdShellConfig): void => {
      expect(config.navigation).toHaveLength(7);

      const expectedNavigation = [
        {i18n: 'i18n.navigation.preziusInfo', icon: 'circleInfo', url: 'http://localhost:4290/prezius-register/'},
        {i18n: 'i18n.navigation.application', icon: 'licenseDraft', url: 'http://localhost:4297/prezius-application/'},
        {i18n: 'i18n.navigation.matchmaking', icon: 'circleArrow', url: 'http://localhost:4221/prezius-matchmaking/'},
        {i18n: 'i18n.navigation.invoices', icon: 'fileText', url: 'http://localhost:4203/prezius-billing/'},
        {i18n: 'i18n.navigation.reporting', icon: 'analytics', url: 'http://localhost:4206/prezius-reporting/'},
        {i18n: 'i18n.navigation.orders', icon: 'cube', url: 'http://localhost:4200/prezius-order/'},
        {i18n: 'i18n.navigation.protocols', icon: 'task', url: 'http://localhost:4269/prezius-analysis/'}
      ];

      expectedNavigation.forEach((expected, index): void => {
        const actual = config.navigation[index];
        expect(actual.i18n).toBe(expected.i18n);
        expect(actual.icon).toBe(expected.icon);
        actual.handler();
        expect(browserLocation.href).toBe(expected.url);
      });
      done();
    });
  });
});

describe('AppComponent – FF=false (legacy navigation)', (): void => {
  let component: AppComponent;
  let fixture: ComponentFixture<AppComponent>;
  let authenticationService: QdAuthenticationService;
  let store: MockStore<AppState>;
  let featureFlagsMockSelector: MemoizedSelector<AppState, FeatureFlags>;

  beforeEach(async (): Promise<void> => {
    await TestBed.configureTestingModule({
      declarations: [AppComponent],
      imports: [TranslateModule.forRoot()],
      providers: [...buildProviders(), provideMockStore()],
      schemas: [NO_ERRORS_SCHEMA]
    }).compileComponents();

    authenticationService = TestBed.inject(QdAuthenticationService);
    store = TestBed.inject(Store) as MockStore<AppState>;
    featureFlagsMockSelector = store.overrideSelector(featureFlagsSelector, disabledFeatureFlags);
    store.refreshState();
  });

  beforeEach((): void => {
    fixture = TestBed.createComponent(AppComponent);
    component = fixture.componentInstance;
  });

  it('should generate the shellConfig without navigation when feature flag PREZIUS_3_0 is disabled', async (): Promise<void> => {
    jest
      .spyOn(authenticationService, 'getClaims')
      .mockReturnValue(of({ userroles: ['prezius_reading_role'] } as QdClaims));

    featureFlagsMockSelector.setResult(disabledFeatureFlags);
    store.refreshState();
    fixture.detectChanges();

    const config = await firstValueFrom(component.shellConfig$);

    expect(config).toBeTruthy();
    expect(config.navigation).toBeFalsy();
  });
});
