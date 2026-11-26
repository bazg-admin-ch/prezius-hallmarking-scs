package ch.admin.bazg.prezius.hallmarking.application.service;

import ch.admin.bazg.prezius.hallmarking.domain.Hallmarking;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.List;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class HallmarkingSummaryUtil {

    public static Hallmarking.HallmarkingType getSummaryOfHallmarkingTypes(final List<Hallmarking> hallmarkingList) {
        final boolean hasSingleSwiss = hallmarkingList.stream()
                                                .anyMatch(hallmarking -> hallmarking.getHallmarkingType() == Hallmarking.HallmarkingType.SINGLE_SWISS);
        final boolean hasSingleInternational = hallmarkingList.stream()
                                                        .anyMatch(hallmarking -> hallmarking.getHallmarkingType() == Hallmarking.HallmarkingType.SINGLE_INTERNATIONAL);
        final boolean hasDouble = hallmarkingList.stream()
                                           .anyMatch(hallmarking -> hallmarking.getHallmarkingType() == Hallmarking.HallmarkingType.DOUBLE);

        if (hasDouble || (hasSingleSwiss && hasSingleInternational)) {
            return Hallmarking.HallmarkingType.DOUBLE;
        } else {
            if (hasSingleSwiss) {
                return Hallmarking.HallmarkingType.SINGLE_SWISS;
            } else if (hasSingleInternational) {
                return Hallmarking.HallmarkingType.SINGLE_INTERNATIONAL;
            }
        }
        return null;
    }

    public static Hallmarking.HallmarkingMethod getSummaryOfHallmarkingMethods(final List<Hallmarking> hallmarkingList) {
        final boolean hasMechanical = hallmarkingList.stream()
                                               .anyMatch(hallmarking -> hallmarking.getHallmarkingMethod() == Hallmarking.HallmarkingMethod.MECHANICAL);
        final boolean hasLaser = hallmarkingList.stream()
                                          .anyMatch(hallmarking -> hallmarking.getHallmarkingMethod() == Hallmarking.HallmarkingMethod.LASER);

        if (hasMechanical && hasLaser) {
            return Hallmarking.HallmarkingMethod.BOTH;
        } else {
            if (hasMechanical) {
                return Hallmarking.HallmarkingMethod.MECHANICAL;
            } else if (hasLaser) {
                return Hallmarking.HallmarkingMethod.LASER;
            }
        }
        return null;
    }
}
