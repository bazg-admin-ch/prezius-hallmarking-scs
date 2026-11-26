package ch.admin.bazg.prezius.hallmarking.adapter.in.kafka;

import ch.admin.bazg.prezius.PreziusBatchModifiedEvent;
import ch.admin.bazg.prezius.hallmarking.application.ports.in.usecase.MarkHallmarkingDoneIfPieceCountZeroUseCase;
import ch.admin.bazg.prezius.hallmarking.domain.domainservice.OrderTypeService;
import ch.admin.bit.jeap.messaging.idempotence.messagehandler.IdempotentMessageHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
@RequiredArgsConstructor
class PreziusBatchModifiedEventAdapter {
    private final MarkHallmarkingDoneIfPieceCountZeroUseCase markHallmarkingDoneIfPieceCountZeroUseCase;

    @Transactional
    @IdempotentMessageHandler
    public void process(final PreziusBatchModifiedEvent event) {
        if(OrderTypeService.isSupportedOrderType(event.getReferences().getOrderRef().getType())) {
            markHallmarkingDoneIfPieceCountZeroUseCase.process(UUID.fromString(event.getReferences().getBatchReference().getBatchId()));
        }
    }
}