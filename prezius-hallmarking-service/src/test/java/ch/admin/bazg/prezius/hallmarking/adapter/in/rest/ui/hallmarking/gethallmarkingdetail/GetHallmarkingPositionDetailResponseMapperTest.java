package ch.admin.bazg.prezius.hallmarking.adapter.in.rest.ui.hallmarking.gethallmarkingdetail;

import ch.admin.bazg.prezius.hallmarking.application.ports.in.usecase.GetHallmarkingPositionDetailUseCase;
import ch.admin.bazg.prezius.hallmarking.domain.Hallmarking;
import ch.admin.bazg.prezius.hallmarking.domain.valueobject.Position;
import ch.admin.bazg.prezius.hallmarking.generator.dto.HallmarkingGenerator;
import ch.admin.bazg.prezius.hallmarking.generator.dto.PositionGenerator;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
@SpringBootTest(classes = GetHallmarkingPositionDetailResponseMapperImpl.class)
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
class GetHallmarkingPositionDetailResponseMapperTest {

    private final GetHallmarkingPositionDetailResponseMapper responseMapper;
    private final PositionGenerator positionGenerator = new PositionGenerator();
    private final HallmarkingGenerator hallmarkingGenerator = new HallmarkingGenerator();

    @Test
    void whenPassedOutput_thenMapToDto() {
        final GetHallmarkingPositionDetailUseCase.Output expectedOutputoutput = createOutput();
        final Position expectedPosition = expectedOutputoutput.position();

        final HallmarkingPositionDetailResponseDto responseDto = responseMapper.toResponseDto(expectedOutputoutput);

        assertThat(responseDto).isNotNull();
        assertThat(responseDto.id()).isEqualTo(expectedPosition.getId());
        assertThat(responseDto.positionNumber()).isEqualTo(expectedPosition.getNumber());
        assertThat(responseDto.goodsType()).isEqualTo(expectedPosition.getGoodsType());
        assertThat(responseDto.batchCount()).isEqualTo(expectedPosition.getBatchCount());
        assertThat(responseDto.pieceCount()).isEqualTo(expectedPosition.getPieceCount());
        assertThat(responseDto.hasSilver()).isEqualTo(expectedPosition.isSilver());
        assertThat(responseDto.hasGold()).isEqualTo(expectedPosition.isGold());
        assertThat(responseDto.hasPlatinum()).isEqualTo(expectedPosition.isPlatinum());
        assertThat(responseDto.hasPalladium()).isEqualTo(expectedPosition.isPalladium());
        assertThat(responseDto.hallmarkingDone()).isEqualTo(expectedPosition.isHallmarkingDone());
        assertThat(responseDto.hallmarkingType()).isEqualTo(expectedOutputoutput.hallmarkingType());
        assertThat(responseDto.hallmarkingMethod()).isEqualTo(expectedOutputoutput.hallmarkingMethod());
        assertThat(responseDto.hallmarkings()).hasSize(1);
        assertThat(responseDto.hallmarkings().getFirst().id())
                .isEqualTo(expectedOutputoutput.hallmarkingList().getFirst().getId());
        assertThat(responseDto.hallmarkings().getFirst().hallmarkingMethod())
                .isEqualTo(expectedOutputoutput.hallmarkingList().getFirst().getHallmarkingMethod());
        assertThat(responseDto.hallmarkings().getFirst().hallmarkingType())
                .isEqualTo(expectedOutputoutput.hallmarkingList().getFirst().getHallmarkingType());
        assertThat(responseDto.hallmarkings().getFirst().hallmarkingToolReference())
                .isEqualTo(expectedOutputoutput.hallmarkingList().getFirst().getHallmarkingToolReference());
    }

    private GetHallmarkingPositionDetailUseCase.Output createOutput() {
        return GetHallmarkingPositionDetailUseCase.Output.builder()
                                                         .position(positionGenerator.generate())
                                                         .hallmarkingList(List.of(hallmarkingGenerator.generate()))
                                                         .hallmarkingType(Hallmarking.HallmarkingType.SINGLE_SWISS)
                                                         .hallmarkingMethod(Hallmarking.HallmarkingMethod.MECHANICAL)
                                                         .build();
    }
}
