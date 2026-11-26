package ch.admin.bazg.prezius.hallmarking.adapter.out.kafka;


import ch.admin.bazg.prezius.PreziusPositionHallmarkingDoneEvent;
import ch.admin.bazg.prezius.hallmarking.application.ports.out.message.PublishTransactionalEventsPort;
import ch.admin.bit.jeap.messaging.transactionaloutbox.outbox.TransactionalOutbox;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@Profile("!mock-messagesender")
@Slf4j
@RequiredArgsConstructor
class KafkaMessageAdapter implements PublishTransactionalEventsPort {

    private final String LOG_MESSAGE = "Sent {}: {}.";

    private final TransactionalOutbox outbox;

    @Override
    public void sendPositionHallmarkingDoneEvent(final UUID positionId) {
        final PreziusPositionHallmarkingDoneEvent event = PreziusPositionHallmarkingDoneEventBuilder.create()
                                                                                                    .idempotenceId(UUID.randomUUID().toString())
                                                                                                    .positionId(positionId)
                                                                                                    .build();

        outbox.sendMessage(event, PreziusPositionHallmarkingDoneEventBuilder.TOPIC_NAME);
        log.info(LOG_MESSAGE, PreziusPositionHallmarkingDoneEventBuilder.TOPIC_NAME, positionId);
    }
}
