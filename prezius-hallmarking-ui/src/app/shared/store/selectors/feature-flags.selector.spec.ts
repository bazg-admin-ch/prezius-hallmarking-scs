import { FeatureFlags } from '../../../models/enums/FeatureFlags';
import { FF_PREZIUS_3_0, featureFlagsSelector } from './feature-flags.selector';

describe('Feature flag selector', (): void => {
  it('given_feature_flags_state_when_selecting_feature_flags_then_return_state', (): void => {
    const mockState: FeatureFlags = {
      PREZIUS_3_0: true
    };

    expect(featureFlagsSelector.projector(mockState)).toStrictEqual({
      PREZIUS_3_0: true
    });
  });

  it('given_feature_flags_state_when_selecting_mark_management_flag_then_return_flag_value', (): void => {
    const mockState: FeatureFlags = {
      PREZIUS_3_0: true
    };

    expect(FF_PREZIUS_3_0.projector(mockState)).toBe(true);
  });
});
