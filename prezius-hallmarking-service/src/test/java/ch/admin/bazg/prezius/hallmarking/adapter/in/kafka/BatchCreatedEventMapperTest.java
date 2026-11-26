package ch.admin.bazg.prezius.hallmarking.adapter.in.kafka;

import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.hallmarking.generator.event.PreziusBatchCreatedEventGenerator;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
@SpringBootTest(classes = BatchCreatedEventMapperImpl.class)
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
class BatchCreatedEventMapperTest {

    private final BatchCreatedEventMapper batchCreatedEventMapper;
    private final PreziusBatchCreatedEventGenerator eventGenerator = new PreziusBatchCreatedEventGenerator();

    @Test
    void toInput_whenValid_thenReturnMapped() {
        final var orderType = "HALLMARKING";
        final var event = eventGenerator.generate(e -> {
            e.getOrderRef().setOrderId(UUID.randomUUID().toString());
            e.getBatchReference().setBatchId(UUID.randomUUID().toString());
            e.getControlOfficeReference().setControlOffice(ControlOffice.ZEMK.getName());
            e.getOrderRef().setType(orderType);
        });

        final var mapped = batchCreatedEventMapper.toInput(event);

        assertThat(mapped.orderId()).hasToString(event.getReferences().getOrderRef().getOrderId());
        assertThat(mapped.orderBusinessId()).isEqualTo(event.getReferences().getOrderRef().getOrderBusinessId());
        assertThat(mapped.positionId()).hasToString(event.getReferences().getBatchReference().getBatchId());
        assertThat(mapped.controlOffice().name()).isEqualTo(event.getReferences().getControlOfficeReference().getControlOffice());
        assertThat(mapped.orderType()).isEqualTo(orderType);
    }
}