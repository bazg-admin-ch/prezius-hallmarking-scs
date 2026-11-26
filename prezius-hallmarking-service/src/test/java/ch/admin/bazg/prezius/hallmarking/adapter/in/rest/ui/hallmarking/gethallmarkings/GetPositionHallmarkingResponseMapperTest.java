package ch.admin.bazg.prezius.hallmarking.adapter.in.rest.ui.hallmarking.gethallmarkings;

import ch.admin.bazg.prezius.hallmarking.application.ports.in.usecase.GetPositionHallmarkingUseCase;
import ch.admin.bazg.prezius.hallmarking.domain.Hallmarking;
import ch.admin.bazg.prezius.hallmarking.domain.valueobject.Position;
import ch.admin.bazg.prezius.hallmarking.generator.dto.PositionGenerator;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
@SpringBootTest(classes = GetPositionHallmarkingResponseMapperImpl.class)
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
class GetPositionHallmarkingResponseMapperTest {

    private final GetPositionHallmarkingResponseMapper responseMapper;
    private final PositionGenerator positionGenerator = new PositionGenerator();

    @Test
    void whenPassedOutputList_thenMapToDto() {
        final GetPositionHallmarkingUseCase.Output expectedOutputoutput = createOutput();
        final Position expectedPosition = expectedOutputoutput.position();

        final List<PositionWithHallmarkingResponseDto> responseDtoList = responseMapper.toResponseDtoList(List.of(expectedOutputoutput));

        assertThat(responseDtoList).hasSize(1);
        assertThat(responseDtoList.getFirst().id()).isEqualTo(expectedPosition.getId());
        assertThat(responseDtoList.getFirst().positionNumber()).isEqualTo(expectedPosition.getNumber());
        assertThat(responseDtoList.getFirst().goodsType()).isEqualTo(expectedPosition.getGoodsType());
        assertThat(responseDtoList.getFirst().batchCount()).isEqualTo(expectedPosition.getBatchCount());
        assertThat(responseDtoList.getFirst().pieceCount()).isEqualTo(expectedPosition.getPieceCount());
        assertThat(responseDtoList.getFirst().hasSilver()).isEqualTo(expectedPosition.isSilver());
        assertThat(responseDtoList.getFirst().hasGold()).isEqualTo(expectedPosition.isGold());
        assertThat(responseDtoList.getFirst().hasPlatinum()).isEqualTo(expectedPosition.isPlatinum());
        assertThat(responseDtoList.getFirst().hasPalladium()).isEqualTo(expectedPosition.isPalladium());
        assertThat(responseDtoList.getFirst().hallmarkingDone()).isEqualTo(expectedPosition.isHallmarkingDone());
        assertThat(responseDtoList.getFirst().hallmarkingType()).isEqualTo(expectedOutputoutput.hallmarkingType());
        assertThat(responseDtoList.getFirst().hallmarkingMethod()).isEqualTo(expectedOutputoutput.hallmarkingMethod());
        assertThat(responseDtoList.getFirst().singleMechanicalHallmarkingCount()).isEqualTo(expectedOutputoutput.singleMechanicalHallmarkingCount());
        assertThat(responseDtoList.getFirst().doubleMechanicalHallmarkingCount()).isEqualTo(expectedOutputoutput.doubleMechanicalHallmarkingCount());
        assertThat(responseDtoList.getFirst().singleLaserHallmarkingCount()).isEqualTo(expectedOutputoutput.singleLaserHallmarkingCount());
        assertThat(responseDtoList.getFirst().doubleLaserHallmarkingCount()).isEqualTo(expectedOutputoutput.doubleLaserHallmarkingCount());
        assertThat(responseDtoList.getFirst().hallmarkable()).isEqualTo(expectedOutputoutput.hallmarkable());
    }

    private GetPositionHallmarkingUseCase.Output createOutput() {
        return GetPositionHallmarkingUseCase.Output.builder()
                                                   .position(positionGenerator.generate())
                                                   .hallmarkingType(Hallmarking.HallmarkingType.SINGLE_SWISS)
                                                   .hallmarkingMethod(Hallmarking.HallmarkingMethod.MECHANICAL)
                                                   .singleMechanicalHallmarkingCount(1)
                                                   .doubleMechanicalHallmarkingCount(2)
                                                   .singleLaserHallmarkingCount(0)
                                                   .doubleLaserHallmarkingCount(0)
                                                   .hallmarkable(true)
                                                   .build();
    }
}
