import { NgModule } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';
import { ReactiveFormsModule } from '@angular/forms';
import { NoopAnimationsModule } from '@angular/platform-browser/animations';
import { QdLanguageModule } from '@quadrel-enterprise-ui/language';
import { QdAuthModule } from '@quadrel-enterprise-ui/auth';
import { APP_ENVIRONMENT, QdFrameworkModule } from '@quadrel-enterprise-ui/framework';

import { appEnvironment, appSetup, authConfig, backendServiceEndpointWithoutTrailingSlash } from '../environments/environment';
import { AppRoutingModule } from './app-routing.module';
import { AppComponent } from './app.component';
import { provideHttpClient, withInterceptorsFromDi } from '@angular/common/http';
import { EffectsModule } from '@ngrx/effects';
import { StoreModule } from '@ngrx/store';
import { StoreDevtoolsModule } from '@ngrx/store-devtools';
import { PositionListComponent } from './position-list/position-list.component';
import { PositionDetailsComponent } from './position-details/position-details.component';
import { HallmarkingFormComponent } from './hallmarking-form/hallmarking-form.component';
import { QrScanDialogComponent } from './qr-scan-dialog/qr-scan-dialog.component';
import { NoAccessComponent } from './no-access/no-access.component';
import { FeatureFlagEffect } from './shared/store/effects/feature-flag.effect';
import { featureFlagsReducer } from './shared/store/reducers/feature-flags.reducer';
import { LayoutComponent } from './layout/layout.component';
import { BASE_PATH } from './modules/openapi';

@NgModule({
  declarations: [
    AppComponent,
    LayoutComponent,
    PositionListComponent,
    PositionDetailsComponent,
    HallmarkingFormComponent,
    QrScanDialogComponent,
    NoAccessComponent
  ],
  bootstrap: [AppComponent],
  imports: [
    BrowserModule,
    AppRoutingModule,
    NoopAnimationsModule,
    ReactiveFormsModule,
    StoreModule.forRoot({
      featureFlags: featureFlagsReducer
    }),
    EffectsModule.forRoot([FeatureFlagEffect]),
    StoreDevtoolsModule.instrument({
      name: 'QdAuthSandbox',
      logOnly: appSetup.production
    }),
    QdFrameworkModule.forRoot(appEnvironment),
    QdAuthModule.forRoot(appSetup, authConfig),
    QdLanguageModule.forRoot({ dynamic: [{ project: 'quadrel', component: 'sandbox' }] })
  ],
  providers: [
    {
      provide: APP_ENVIRONMENT,
      useValue: appEnvironment
    },
    {
      provide: BASE_PATH,
      useValue: backendServiceEndpointWithoutTrailingSlash,
    },
    provideHttpClient(withInterceptorsFromDi())
  ]
})
export class AppModule {}
