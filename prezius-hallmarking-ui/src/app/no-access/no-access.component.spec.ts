import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpClientModule } from '@angular/common/http';
import { QdAuthorizationService } from '@quadrel-enterprise-ui/auth';
import { TranslateLoader, TranslateModule } from '@ngx-translate/core';
import { CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA } from '@angular/core';
import { NoAccessComponent } from "./no-access.component";
import { FakeTranslateLoader, mockAuthorizationService } from '../test/service-mocks';
import { RouterTestingModule } from "@angular/router/testing";

describe('NoAccessComponent', (): void => {
  let component: NoAccessComponent;
  let fixture: ComponentFixture<NoAccessComponent>;

  beforeEach(async (): Promise<void> => {
    await TestBed.configureTestingModule({
      declarations: [NoAccessComponent],
      imports: [
        HttpClientModule,
        RouterTestingModule,
        TranslateModule.forRoot({
          loader: { provide: TranslateLoader, useClass: FakeTranslateLoader }
        })
      ],
      providers: [{ provide: QdAuthorizationService, useValue: mockAuthorizationService }],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA]
    }).compileComponents();
  });

  beforeEach((): void => {
    fixture = TestBed.createComponent(NoAccessComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('pageConfigConfig title is correct', (): void => {
    expect(component.pageConfig.title.i18n).toBe('i18n.forbidden.noAccess')
  });
});
