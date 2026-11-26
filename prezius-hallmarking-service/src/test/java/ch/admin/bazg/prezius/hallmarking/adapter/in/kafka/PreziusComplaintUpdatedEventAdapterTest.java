package ch.admin.bazg.prezius.hallmarking.adapter.in.kafka;

import ch.admin.bazg.prezius.hallmarking.application.ports.in.usecase.MarkHallmarkingDoneIfPieceCountZeroUseCase;
import ch.admin.bazg.prezius.hallmarking.generator.event.PreziusComplaintUpdatedEventGenerator;
import ch.admin.bit.jeap.messaging.avro.security.AvroClassSecurity;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.mockito.Mockito.verify;


@ExtendWith(MockitoExtension.class)
class PreziusComplaintUpdatedEventAdapterTest {

    @Mock
    private MarkHallmarkingDoneIfPieceCountZeroUseCase markHallmarkingDoneIfPieceCountZeroUseCase;
    @InjectMocks
    private PreziusComplaintUpdatedEventAdapter adapterUnderTest;

    private final PreziusComplaintUpdatedEventGenerator eventGenerator = new PreziusComplaintUpdatedEventGenerator();

    @BeforeAll
    static void installAvroClassWhitelist() {
        AvroClassSecurity.installDefaultIfMissing();
    }

    @Test
    void process_validEventReceived_thenCallUseCase() {
        final var positionId = UUID.randomUUID();
        final var orderId = UUID.randomUUID().toString();
        final var event = eventGenerator.generate(e -> {
            e.getOrderReference().setOrderId(orderId);
            e.getPositionReference().setPositionId(positionId.toString());
        });

        adapterUnderTest.process(event);

        verify(markHallmarkingDoneIfPieceCountZeroUseCase).process(positionId);
    }
}