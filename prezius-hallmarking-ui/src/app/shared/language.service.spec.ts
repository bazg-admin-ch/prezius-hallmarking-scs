import { TestBed } from '@angular/core/testing';
import { TranslateService } from '@ngx-translate/core';
import { TranslateLoader, TranslateModule } from '@ngx-translate/core';
import { LanguageService } from './language.service';
import { Subject } from 'rxjs';
import { firstValueFrom } from 'rxjs';
import { FakeTranslateLoader } from '../test/service-mocks';

describe('LanguageService', () => {
  let service: LanguageService;
  let mockTranslateService: any;

  beforeEach(() => {
    mockTranslateService = {
      use: jest.fn(),
      onLangChange: new Subject()
    };

    localStorage.clear();

    TestBed.configureTestingModule({
      imports: [TranslateModule.forRoot({ loader: { provide: TranslateLoader, useClass: FakeTranslateLoader } })],
      providers: [LanguageService, { provide: TranslateService, useValue: mockTranslateService }]
    });

    service = TestBed.inject(LanguageService);
  });

  afterEach(() => {
    localStorage.clear();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('constructor subscribes to _language and calls translateService.use on init', () => {
    expect(mockTranslateService.use).toHaveBeenCalled();
  });

  it('constructor calls translateService.use with default language "de" when no localStorage entry', () => {
    localStorage.removeItem('language');
    // Recreate service to test constructor behavior with no localStorage entry
    TestBed.resetTestingModule();
    TestBed.configureTestingModule({
      imports: [TranslateModule.forRoot({ loader: { provide: TranslateLoader, useClass: FakeTranslateLoader } })],
      providers: [LanguageService, { provide: TranslateService, useValue: mockTranslateService }]
    });
    mockTranslateService.use.mockClear();
    const freshService = TestBed.inject(LanguageService);
    expect(mockTranslateService.use).toHaveBeenCalledWith('de');
  });

  it('constructor uses language from localStorage when available', () => {
    localStorage.setItem('language', 'fr');
    mockTranslateService.use.mockClear();
    TestBed.resetTestingModule();
    TestBed.configureTestingModule({
      imports: [TranslateModule.forRoot({ loader: { provide: TranslateLoader, useClass: FakeTranslateLoader } })],
      providers: [LanguageService, { provide: TranslateService, useValue: mockTranslateService }]
    });
    const freshService = TestBed.inject(LanguageService);
    expect(mockTranslateService.use).toHaveBeenCalledWith('fr');
  });

  it('constructor sets localStorage entry for language', () => {
    expect(localStorage.getItem('language')).not.toBeNull();
  });

  it('language$ emits the current language', async () => {
    const lang = await firstValueFrom(service.language$);
    expect(lang).toBeDefined();
    expect(typeof lang).toBe('string');
  });

  it('onLanguageChange calls translateService.use with the language from event detail', () => {
    mockTranslateService.use.mockClear();
    const event = { detail: 'it' };
    service.onLanguageChange(event);
    expect(mockTranslateService.use).toHaveBeenCalledWith('it');
  });

  it('onLanguageChange updates localStorage with new language', () => {
    service.onLanguageChange({ detail: 'fr' });
    expect(localStorage.getItem('language')).toBe('fr');
  });

  it('onLanguageChange calls translateService.use for each language change', () => {
    mockTranslateService.use.mockClear();
    service.onLanguageChange({ detail: 'de' });
    service.onLanguageChange({ detail: 'it' });
    expect(mockTranslateService.use).toHaveBeenCalledTimes(2);
    expect(mockTranslateService.use).toHaveBeenLastCalledWith('it');
  });

  it('ngOnDestroy completes the language BehaviorSubject', () => {
    let completed = false;
    service.language$.subscribe({ complete: () => (completed = true) });
    service.ngOnDestroy();
    expect(completed).toBe(true);
  });
});
