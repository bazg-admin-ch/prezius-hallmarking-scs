package ch.admin.bazg.prezius.hallmarking.adapter.in.kafka;

import ch.admin.bazg.prezius.PreziusComplaintUpdatedEvent;
import ch.admin.bazg.prezius.hallmarking.application.ports.in.usecase.MarkHallmarkingDoneIfPieceCountZeroUseCase;
import ch.admin.bit.jeap.messaging.idempotence.messagehandler.IdempotentMessageHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
@RequiredArgsConstructor
class PreziusComplaintUpdatedEventAdapter {

    private final MarkHallmarkingDoneIfPieceCountZeroUseCase markHallmarkingDoneIfPieceCountZeroUseCase;

    @Transactional
    @IdempotentMessageHandler
    public void process(final PreziusComplaintUpdatedEvent event) {
        markHallmarkingDoneIfPieceCountZeroUseCase.process(UUID.fromString(event.getReferences().getPositionReference().getPositionId()));
    }
}
