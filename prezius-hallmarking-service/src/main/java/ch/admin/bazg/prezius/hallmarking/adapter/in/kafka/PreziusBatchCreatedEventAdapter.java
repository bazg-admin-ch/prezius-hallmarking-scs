package ch.admin.bazg.prezius.hallmarking.adapter.in.kafka;

import ch.admin.bazg.prezius.PreziusBatchCreatedEvent;
import ch.admin.bazg.prezius.hallmarking.application.ports.in.usecase.CreatePositionContextUseCase;
import ch.admin.bit.jeap.messaging.idempotence.messagehandler.IdempotentMessageHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
class PreziusBatchCreatedEventAdapter {

    private final CreatePositionContextUseCase createPositionContextUseCase;
    private final BatchCreatedEventMapper batchCreatedEventMapper;

    @Transactional
    @IdempotentMessageHandler
    public void process(final PreziusBatchCreatedEvent event) {
        final CreatePositionContextUseCase.Input input = batchCreatedEventMapper.toInput(event);
        createPositionContextUseCase.process(input);
    }
}