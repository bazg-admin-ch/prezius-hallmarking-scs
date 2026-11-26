package ch.admin.bazg.prezius.hallmarking.adapter.in.kafka;

import ch.admin.bazg.prezius.PreziusBatchCancelledEvent;
import ch.admin.bazg.prezius.hallmarking.application.ports.in.usecase.DeleteHallmarkingsAndPositionContextUseCase;
import ch.admin.bit.jeap.messaging.idempotence.messagehandler.IdempotentMessageHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
@RequiredArgsConstructor
class PreziusBatchCancelledEventAdapter {

    private final DeleteHallmarkingsAndPositionContextUseCase deleteHallmarkingsAndPositionContextUseCase;

    @Transactional
    @IdempotentMessageHandler
    public void process(final PreziusBatchCancelledEvent event) {
        deleteHallmarkingsAndPositionContextUseCase.process(
                UUID.fromString(event.getReferences().getBatchReference().getBatchId()),
                event.getReferences().getOrderRef().getType()
                );
    }
}