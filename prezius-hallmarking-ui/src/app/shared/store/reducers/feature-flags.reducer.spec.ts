import { featureFlagsReceived } from '../actions/feature-flag.action';
import { FeatureFlags } from '../../../models/enums/FeatureFlags';
import { featureFlagsReducer, initialFeatureFlagsState } from './feature-flags.reducer';

describe('FeatureFlag Reducer Test', (): void => {
  it('given_unknown_action_when_reducer_runs_then_return_initial_state', (): void => {
    const action = {
      PREZIUS_3_0: false
    } as any;
    const state = featureFlagsReducer(initialFeatureFlagsState, action);

    expect(state).toBe(initialFeatureFlagsState);
  });

  it('given_feature_flags_received_when_reducer_runs_then_update_state', (): void => {
    const action = featureFlagsReceived({
      featureFlags: {
        PREZIUS_3_0: true
      } as FeatureFlags
    });

    const state = featureFlagsReducer(initialFeatureFlagsState, action);

    expect(state).toStrictEqual({
      PREZIUS_3_0: true
    });
  });
});
