package ch.admin.bazg.prezius.hallmarking.adapter.in.rest.ui.hallmarking.create;

import ch.admin.bazg.prezius.hallmarking.generator.dto.HallmarkingGenerator;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
@SpringBootTest(classes = CreateHallmarkingResponseMapperImpl.class)
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
class CreateHallmarkingResponseMapperTest {

    private final CreateHallmarkingResponseMapper createHallmarkingResponseMapper;
    private final HallmarkingGenerator hallmarkingGenerator = new HallmarkingGenerator();

    @Test
    void toInput_whenDtoPassed_thenMapToInput() {
        final var hallmarking = hallmarkingGenerator.generate();

        final var mapped = createHallmarkingResponseMapper.toResponseDto(hallmarking);

        assertThat(mapped.id()).isEqualTo(hallmarking.getId());
        assertThat(mapped.positionId()).isEqualTo(hallmarking.getPositionContext().getPositionId());
        assertThat(mapped.hallmarkingMethod()).isEqualTo(hallmarking.getHallmarkingMethod());
        assertThat(mapped.hallmarkingType()).isEqualTo(hallmarking.getHallmarkingType());
        assertThat(mapped.hallmarkingToolReference()).isEqualTo(hallmarking.getHallmarkingToolReference());
    }
}
