package ch.admin.bazg.prezius.hallmarking.adapter.in.kafka;

import ch.admin.bazg.prezius.PreziusBatchCancelledEvent;
import ch.admin.bazg.prezius.PreziusBatchCreatedEvent;
import ch.admin.bazg.prezius.PreziusBatchModifiedEvent;
import ch.admin.bazg.prezius.PreziusComplaintUpdatedEvent;
import ch.admin.bazg.prezius.common.kafka.consumer.PreziusMessageConsumer;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
class KafkaEventConsumer {

    private final PreziusBatchCancelledEventAdapter preziusBatchCancelledEventAdapter;
    private final PreziusBatchModifiedEventAdapter preziusBatchModifiedEventAdapter;
    private final PreziusComplaintUpdatedEventAdapter preziusComplaintUpdatedEventAdapter;
    private final PreziusBatchCreatedEventAdapter preziusBatchCreatedEventAdapter;
    private final PreziusMessageConsumer messageConsumer;

    @KafkaListener(topics = PreziusBatchCreatedEvent.TypeRef.DEFAULT_TOPIC)
    public void consume(final PreziusBatchCreatedEvent event, final Acknowledgment ack) {
        messageConsumer.consumeWithErrorHandling(e -> preziusBatchCreatedEventAdapter.process(event), event, ack);
    }

    @KafkaListener(topics = PreziusBatchCancelledEvent.TypeRef.DEFAULT_TOPIC)
    public void consume(final PreziusBatchCancelledEvent event, final Acknowledgment ack) {
        messageConsumer.consumeWithErrorHandling(e -> preziusBatchCancelledEventAdapter.process(event), event, ack);
    }

    @KafkaListener(topics = PreziusBatchModifiedEvent.TypeRef.DEFAULT_TOPIC)
    public void consume(final PreziusBatchModifiedEvent event, final Acknowledgment ack) {
        messageConsumer.consumeWithErrorHandling(e -> preziusBatchModifiedEventAdapter.process(event), event, ack);
    }

    @KafkaListener(topics = PreziusComplaintUpdatedEvent.TypeRef.DEFAULT_TOPIC)
    public void consume(final PreziusComplaintUpdatedEvent event, final Acknowledgment ack) {
        messageConsumer.consumeWithErrorHandling(e -> preziusComplaintUpdatedEventAdapter.process(event), event, ack);
    }
}
