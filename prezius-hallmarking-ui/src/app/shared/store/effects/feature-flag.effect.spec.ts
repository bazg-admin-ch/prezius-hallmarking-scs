import { TestBed } from '@angular/core/testing';
import { provideMockActions } from '@ngrx/effects/testing';
import { Action } from '@ngrx/store';
import { Observable, throwError } from 'rxjs';
import { TestScheduler } from 'rxjs/testing';
import { FeatureFlags } from '../../../models/enums/FeatureFlags';
import { FeatureFlagsService } from '../../../service/feature-flags.service';
import { featureFlagsReceived, loadFeatureFlags, loadFeatureFlagsFailed } from '../actions/feature-flag.action';
import { FeatureFlagEffect } from './feature-flag.effect';

describe('Feature Flag Effects', (): void => {
  let actions$: Observable<Action>;
  let mockFeatureFlagsService: Partial<jest.Mocked<FeatureFlagsService>>;
  let effects: FeatureFlagEffect;
  let testScheduler: TestScheduler;

  beforeEach((): void => {
    actions$ = new Observable<Action>();
    mockFeatureFlagsService = {
      getFeatureFlags: jest.fn()
    };

    TestBed.configureTestingModule({
      providers: [
        FeatureFlagEffect,
        provideMockActions(() => actions$),
        {
          provide: FeatureFlagsService,
          useValue: mockFeatureFlagsService
        }
      ]
    });

    effects = TestBed.inject(FeatureFlagEffect);
    testScheduler = new TestScheduler((actual: unknown, expected: unknown): void => {
      expect(actual).toEqual(expected);
    });
  });

  it('given_successful_request_when_loading_feature_flags_then_dispatch_success_action', (): void => {
    testScheduler.run(({ cold, hot, expectObservable }): void => {
      const featureFlags: FeatureFlags = {
        PREZIUS_3_0: true
      };

      actions$ = hot('-a', { a: loadFeatureFlags() });
      mockFeatureFlagsService.getFeatureFlags?.mockReturnValue(cold('--a|', { a: featureFlags }));

      expectObservable(effects.loadFeatureFlags$).toBe('---c', {
        c: featureFlagsReceived({ featureFlags })
      });
    });
  });

  it('given_failed_request_when_loading_feature_flags_then_dispatch_failed_action', (): void => {
    const consoleErrorSpy = jest.spyOn(console, 'error').mockImplementation((): void => undefined);

    testScheduler.run(({ hot, expectObservable }): void => {
      const mockError = new Error('request failed');

      actions$ = hot('-a', { a: loadFeatureFlags() });
      mockFeatureFlagsService.getFeatureFlags?.mockReturnValue(throwError(() => mockError));

      expectObservable(effects.loadFeatureFlags$).toBe('-c', {
        c: loadFeatureFlagsFailed({ error: mockError })
      });
    });

    consoleErrorSpy.mockRestore();
  });
});
