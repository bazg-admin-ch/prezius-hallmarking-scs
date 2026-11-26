package ch.admin.bazg.prezius.hallmarking.application.service;

import ch.admin.bazg.prezius.hallmarking.domain.Hallmarking;
import ch.admin.bazg.prezius.hallmarking.generator.dto.HallmarkingGenerator;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class HallmarkingSummaryUtilTest {

    private static final HallmarkingGenerator hallmarkingGenerator = new HallmarkingGenerator();

    @ParameterizedTest(name = "Should return summary of hallmarking methods")
    @MethodSource("provideValuesHallmarkingMethods")
    void testGetSummaryOfHallmarkingMethods(final Hallmarking.HallmarkingMethod result, final List<Hallmarking> hallmarkingList) {
        assertThat(result).isEqualTo(HallmarkingSummaryUtil.getSummaryOfHallmarkingMethods(hallmarkingList));
    }

    @ParameterizedTest(name = "Should return summary of hallmarking types")
    @MethodSource("provideValuesHallmarkingTypes")
    void testGetSummaryOfHallmarkingTypes(final Hallmarking.HallmarkingType result, final List<Hallmarking> hallmarkingList) {
        assertThat(result).isEqualTo(HallmarkingSummaryUtil.getSummaryOfHallmarkingTypes(hallmarkingList));
    }

    private static Stream<Arguments> provideValuesHallmarkingMethods() {
        final Hallmarking hallmarkingWithLaser = hallmarkingGenerator.generate(h -> h.hallmarkingMethod(Hallmarking.HallmarkingMethod.LASER));
        final Hallmarking hallmarkingWithMechanical = hallmarkingGenerator.generate(h -> h.hallmarkingMethod(Hallmarking.HallmarkingMethod.MECHANICAL));
        final Hallmarking hallmarkingWithBoth = hallmarkingGenerator.generate(h -> h.hallmarkingMethod(Hallmarking.HallmarkingMethod.BOTH));

        return Stream.of(
                Arguments.of(null, List.of()),
                Arguments.of(null, List.of(hallmarkingWithBoth)),
                Arguments.of(Hallmarking.HallmarkingMethod.LASER, List.of(hallmarkingWithLaser)),
                Arguments.of(Hallmarking.HallmarkingMethod.MECHANICAL, List.of(hallmarkingWithMechanical)),
                Arguments.of(Hallmarking.HallmarkingMethod.BOTH, List.of(hallmarkingWithLaser, hallmarkingWithMechanical))
                        );
    }

    private static Stream<Arguments> provideValuesHallmarkingTypes() {
        final Hallmarking hallmarkingSingleSwiss = hallmarkingGenerator.generate(h -> h.hallmarkingType(Hallmarking.HallmarkingType.SINGLE_SWISS));
        final Hallmarking hallmarkingDouble = hallmarkingGenerator.generate(h -> h.hallmarkingType(Hallmarking.HallmarkingType.DOUBLE));
        final Hallmarking hallmarkingSingleInternational = hallmarkingGenerator.generate(h -> h.hallmarkingType(Hallmarking.HallmarkingType.SINGLE_INTERNATIONAL));

        return Stream.of(
                Arguments.of(null, List.of()),
                Arguments.of(Hallmarking.HallmarkingType.SINGLE_SWISS, List.of(hallmarkingSingleSwiss)),
                Arguments.of(Hallmarking.HallmarkingType.SINGLE_INTERNATIONAL, List.of(hallmarkingSingleInternational)),
                Arguments.of(Hallmarking.HallmarkingType.DOUBLE, List.of(hallmarkingDouble)),
                Arguments.of(Hallmarking.HallmarkingType.DOUBLE, List.of(hallmarkingSingleSwiss, hallmarkingSingleInternational))
                        );
    }
}
