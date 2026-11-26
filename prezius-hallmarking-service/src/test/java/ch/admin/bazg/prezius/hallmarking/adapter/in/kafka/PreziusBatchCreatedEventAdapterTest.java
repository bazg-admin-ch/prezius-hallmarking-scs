package ch.admin.bazg.prezius.hallmarking.adapter.in.kafka;

import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.hallmarking.application.ports.in.usecase.CreatePositionContextUseCase;
import ch.admin.bazg.prezius.hallmarking.generator.event.PreziusBatchCreatedEventGenerator;
import ch.admin.bit.jeap.messaging.avro.security.AvroClassSecurity;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PreziusBatchCreatedEventAdapterTest {

    @Mock
    private CreatePositionContextUseCase createPositionContextUseCase;
    @Mock
    private BatchCreatedEventMapper batchCreatedEventMapper;
    @InjectMocks
    private PreziusBatchCreatedEventAdapter adapterUnderTest;

    private final PreziusBatchCreatedEventGenerator eventGenerator = new PreziusBatchCreatedEventGenerator();

    @BeforeAll
    static void installAvroClassWhitelist() {
        AvroClassSecurity.installDefaultIfMissing();
    }

    @Test
    void process_validEventReceived_thenCallUseCase() {
        final var orderBusinessId = "obid";
        final var positionId = UUID.randomUUID();
        final var event = eventGenerator.generate(e -> {
            e.getOrderRef().setOrderId(UUID.randomUUID().toString());
            e.getOrderRef().setOrderBusinessId(orderBusinessId);
            e.getBatchReference().setBatchId(positionId.toString());
            e.getControlOfficeReference().setControlOffice(ControlOffice.ZEMK.getName());
        });
        final var input = Mockito.mock(CreatePositionContextUseCase.Input.class);
        when(batchCreatedEventMapper.toInput(event)).thenReturn(input);

        adapterUnderTest.process(event);

        verify(createPositionContextUseCase).process(input);
    }
}