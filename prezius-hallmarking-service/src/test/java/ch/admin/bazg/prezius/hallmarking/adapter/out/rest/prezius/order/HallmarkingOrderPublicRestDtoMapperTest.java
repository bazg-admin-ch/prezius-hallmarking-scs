package ch.admin.bazg.prezius.hallmarking.adapter.out.rest.prezius.order;


import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.common.domain.order.RiskProfile;
import ch.admin.bazg.prezius.common.domain.order.hallmarking.GoodsType;
import ch.admin.bazg.prezius.common.dto.HallmarkingOrderPublicRestDto;
import ch.admin.bazg.prezius.common.dto.HallmarkingPositionPublicRestDto;
import ch.admin.bazg.prezius.hallmarking.domain.valueobject.Order;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
@SpringBootTest(classes = {HallmarkingOrderPublicRestDtoMapperImpl.class, HallmarkingPositionPublicRestDtoMapperImpl.class})
class HallmarkingOrderPublicRestDtoMapperTest {

    @Autowired
    private HallmarkingOrderPublicRestDtoMapper mapperUnderTest;

    @Test
    void toModel_whenInputPresent_thenMapToModel() {
        final var positionId = UUID.randomUUID();
        final var orderId = UUID.randomUUID();
        final var orderBusinessId = "order_123";
        final var hallmarkingPositionPublicRestDto = new HallmarkingPositionPublicRestDto(
                positionId, orderId,
                orderBusinessId, 5,
                1, 2,
                GoodsType.NO_CONTROL, true, true,
                true, true,
                null, "tool_354", 6,
                0, true,
                true, true,
                true, true, true, false,
                new HallmarkingPositionPublicRestDto.AnalysisOrderReferenceDto(UUID.randomUUID(), "analysisOrderId"),
                null, null,
                null, null
        );
        final var hallmarkingOrderPublicRestDto = new HallmarkingOrderPublicRestDto(
                orderId, orderBusinessId, ControlOffice.NOIC,
                null, "intermediary", true,
                false, false,
                null, null, null,
                null, null,
                List.of(hallmarkingPositionPublicRestDto), RiskProfile.LOW,
                false
        );

        final Order mapped = mapperUnderTest.toModel(hallmarkingOrderPublicRestDto);

        assertThat(mapped.getOrderId()).isEqualTo(hallmarkingOrderPublicRestDto.id());
        assertThat(mapped.getId()).isEqualTo(hallmarkingOrderPublicRestDto.orderBusinessId());
        assertThat(mapped.getOffice().getName()).isEqualTo(hallmarkingOrderPublicRestDto.office().getName());
        assertThat(mapped.getOffice().getCode()).isEqualTo(hallmarkingOrderPublicRestDto.office().getCode());
        assertThat(mapped.getOffice().getTenant()).isEqualTo(hallmarkingOrderPublicRestDto.office().getTenant());
        assertThat(mapped.getBusinessPartner().getId()).isEqualTo(hallmarkingOrderPublicRestDto.businessPartnerId());
        assertThat(mapped.getIntermediaryBusinessPartner().getId()).isEqualTo(hallmarkingOrderPublicRestDto.intermediaryBusinessPartnerId());
        assertThat(mapped.getPositions()).hasSize(1);
        assertThat(mapped.getPositions().getFirst().getId()).isEqualTo(positionId);
        assertThat(mapped.getPositions().getFirst().getOrderId()).isEqualTo(orderId);
        assertThat(mapped.getPositions().getFirst().getOrderBusinessId()).isEqualTo(orderBusinessId);
        assertThat(mapped.getPositions().getFirst().getNumber()).isEqualTo(2);
        assertThat(mapped.getPositions().getFirst().getBatchCount()).isEqualTo(5);
        assertThat(mapped.getPositions().getFirst().getPieceCount()).isEqualTo(6);
        assertThat(mapped.getPositions().getFirst().isGold()).isTrue();
        assertThat(mapped.getPositions().getFirst().isSilver()).isTrue();
        assertThat(mapped.getPositions().getFirst().isPlatinum()).isTrue();
        assertThat(mapped.getPositions().getFirst().isPalladium()).isTrue();
        assertThat(mapped.getPositions().getFirst().isFormalExamDone()).isTrue();
        assertThat(mapped.getPositions().getFirst().isMaterialExamDone()).isTrue();
        assertThat(mapped.getPositions().getFirst().isValidationDone()).isTrue();
        assertThat(mapped.getPositions().getFirst().isComplaintResolved()).isTrue();
        assertThat(mapped.getPositions().getFirst().isHallmarkingDone()).isTrue();
        assertThat(mapped.getPositions().getFirst().getGoodsType()).isEqualTo(GoodsType.NO_CONTROL);
        assertThat(mapped.getPositions().getFirst().getTool()).isEqualTo("tool_354");
    }
}
