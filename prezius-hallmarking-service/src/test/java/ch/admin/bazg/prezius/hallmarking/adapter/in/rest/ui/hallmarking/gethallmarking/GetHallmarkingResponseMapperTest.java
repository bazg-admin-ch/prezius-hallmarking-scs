package ch.admin.bazg.prezius.hallmarking.adapter.in.rest.ui.hallmarking.gethallmarking;

import ch.admin.bazg.prezius.hallmarking.generator.dto.HallmarkingGenerator;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
@SpringBootTest(classes = ch.admin.bazg.prezius.hallmarking.adapter.in.rest.ui.hallmarking.gethallmarking.GetHallmarkingResponseMapperImpl.class)
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
class GetHallmarkingResponseMapperTest {

    private final GetHallmarkingResponseMapper mapperUnderTest;
    private final HallmarkingGenerator hallmarkingGenerator = new HallmarkingGenerator();

    @Test
    void whenDtoPassed_thenMapToResponse() {
        final var hallmarking = hallmarkingGenerator.generate();

        final var mapped = mapperUnderTest.toResponseDto(hallmarking);

        assertThat(mapped.id()).isEqualTo(hallmarking.getId());
        assertThat(mapped.positionId()).isEqualTo(hallmarking.getPositionContext().getPositionId());
        assertThat(mapped.hallmarkingMethod()).isEqualTo(hallmarking.getHallmarkingMethod());
        assertThat(mapped.hallmarkingType()).isEqualTo(hallmarking.getHallmarkingType());
        assertThat(mapped.hallmarkingToolReference()).isEqualTo(hallmarking.getHallmarkingToolReference());
    }
}
