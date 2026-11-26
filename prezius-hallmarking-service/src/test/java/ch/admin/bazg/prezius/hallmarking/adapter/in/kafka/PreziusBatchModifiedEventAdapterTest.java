package ch.admin.bazg.prezius.hallmarking.adapter.in.kafka;

import ch.admin.bazg.prezius.hallmarking.application.ports.in.usecase.MarkHallmarkingDoneIfPieceCountZeroUseCase;
import ch.admin.bazg.prezius.hallmarking.generator.event.PreziusBatchModifiedEventGenerator;
import ch.admin.bit.jeap.messaging.avro.security.AvroClassSecurity;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;


@ExtendWith(MockitoExtension.class)
class PreziusBatchModifiedEventAdapterTest {

    @Mock
    private MarkHallmarkingDoneIfPieceCountZeroUseCase markHallmarkingDoneIfPieceCountZeroUseCase;
    @InjectMocks
    private PreziusBatchModifiedEventAdapter adapterUnderTest;

    private final PreziusBatchModifiedEventGenerator eventGenerator = new PreziusBatchModifiedEventGenerator();

    @BeforeAll
    static void installAvroClassWhitelist() {
        AvroClassSecurity.installDefaultIfMissing();
    }

    @Test
    void process_whenOrderTypeHallmarking_thenCallUseCase() {
        final var positionId = UUID.randomUUID();
        final var orderBusinessId = UUID.randomUUID().toString();
        final var orderType = "HALLMARKING";
        final var event = eventGenerator.generate(e -> {
            e.getOrderRef().setOrderBusinessId(orderBusinessId);
            e.getOrderReference().setType(orderType);
            e.getOrderRef().setType(orderType);
            e.getBatchReference().setBatchId(positionId.toString());
        });

        adapterUnderTest.process(event);

        verify(markHallmarkingDoneIfPieceCountZeroUseCase).process(positionId);
    }

    @Test
    void process_whenOrderTypeNotHallmarking_thenDontCallUseCase() {
        final var positionId = UUID.randomUUID();
        final var orderBusinessId = UUID.randomUUID().toString();
        final var orderType = "ANALYSIS";
        final var event = eventGenerator.generate(e -> {
            e.getOrderRef().setOrderBusinessId(orderBusinessId);
            e.getOrderReference().setType(orderType);
            e.getOrderRef().setType(orderType);
            e.getBatchReference().setBatchId(positionId.toString());
        });

        adapterUnderTest.process(event);

        verify(markHallmarkingDoneIfPieceCountZeroUseCase, never()).process(any());
    }
}