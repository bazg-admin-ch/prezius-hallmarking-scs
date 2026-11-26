package ch.admin.bazg.prezius.hallmarking.adapter.in.rest.publicapi.hallmarking;

import ch.admin.bazg.prezius.hallmarking.domain.Hallmarking;
import ch.admin.bazg.prezius.hallmarking.generator.dto.HallmarkingGenerator;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
@SpringBootTest(classes = {HallmarkingPublicRestDtoMapperImpl.class, HallmarkingGenerator.class})
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
class HallmarkingPublicRestDtoMapperTest {

    private final HallmarkingGenerator hallmarkingGenerator;
    private final HallmarkingPublicRestDtoMapper hallmarkingPublicRestDtoMapper;

    @Test
    void toRestDto_whenModelPassed_thenMapToDto() {
        final Hallmarking hallmarking = this.hallmarkingGenerator.generate();

        final HallmarkingPublicDto mapped = this.hallmarkingPublicRestDtoMapper.toRestDto(hallmarking);

        assertThat(mapped.id()).isEqualTo(hallmarking.getId());
        assertThat(mapped.positionId()).isEqualTo(hallmarking.getPositionContext().getPositionId());
        assertThat(mapped.orderBusinessId()).isEqualTo(hallmarking.getPositionContext().getOrderBusinessId());
        assertThat(mapped.hallmarkingType()).isEqualTo(hallmarking.getHallmarkingType());
        assertThat(mapped.hallmarkingMethod()).isEqualTo(hallmarking.getHallmarkingMethod());
        assertThat(mapped.hallmarkingToolReference()).isEqualTo(hallmarking.getHallmarkingToolReference());
        assertThat(mapped.creationDate()).isEqualTo(hallmarking.getCreationDate());
        assertThat(mapped.deletionDate()).isEqualTo(hallmarking.getDeletionDate());
        assertThat(mapped.id()).isEqualTo(hallmarking.getId());
    }
}
