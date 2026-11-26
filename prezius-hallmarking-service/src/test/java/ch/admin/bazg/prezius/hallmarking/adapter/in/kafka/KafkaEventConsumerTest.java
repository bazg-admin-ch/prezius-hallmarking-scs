package ch.admin.bazg.prezius.hallmarking.adapter.in.kafka;

import ch.admin.bazg.prezius.PreziusBatchCancelledEvent;
import ch.admin.bazg.prezius.PreziusBatchCreatedEvent;
import ch.admin.bazg.prezius.PreziusBatchModifiedEvent;
import ch.admin.bazg.prezius.PreziusComplaintUpdatedEvent;
import ch.admin.bazg.prezius.common.kafka.consumer.PreziusMessageConsumer;
import ch.admin.bazg.prezius.hallmarking.generator.event.PreziusBatchCancelledEventGenerator;
import ch.admin.bazg.prezius.hallmarking.generator.event.PreziusBatchCreatedEventGenerator;
import ch.admin.bazg.prezius.hallmarking.generator.event.PreziusBatchModifiedEventGenerator;
import ch.admin.bazg.prezius.hallmarking.generator.event.PreziusComplaintUpdatedEventGenerator;
import ch.admin.bit.jeap.messaging.avro.AvroMessage;
import ch.admin.bit.jeap.messaging.avro.security.AvroClassSecurity;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.support.Acknowledgment;

import java.util.function.Consumer;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

@SuppressWarnings("unchecked")
@ExtendWith(MockitoExtension.class)
class KafkaEventConsumerTest {

    private final PreziusBatchCancelledEventGenerator batchCancelledEventGenerator = new PreziusBatchCancelledEventGenerator();
    private final PreziusComplaintUpdatedEventGenerator complaintUpdatedEvent = new PreziusComplaintUpdatedEventGenerator();
    private final PreziusBatchModifiedEventGenerator batchModifiedEventGenerator = new PreziusBatchModifiedEventGenerator();
    private final PreziusBatchCreatedEventGenerator batchCreatedEventGenerator = new PreziusBatchCreatedEventGenerator();

    @Mock
    private PreziusBatchCancelledEventAdapter preziusBatchCancelledEventAdapter;
    @Mock
    private PreziusBatchModifiedEventAdapter preziusBatchModifiedEventAdapter;
    @Mock
    private PreziusComplaintUpdatedEventAdapter preziusComplaintUpdatedEventAdapter;
    @Mock
    private PreziusBatchCreatedEventAdapter preziusBatchCreatedEventAdapter;

    @InjectMocks
    private KafkaEventConsumer consumerUnderTest;

    @Mock
    private Acknowledgment ack;

    @Mock
    private PreziusMessageConsumer messageConsumer;

    @BeforeAll
    static void installAvroClassWhitelist() {
        AvroClassSecurity.installDefaultIfMissing();
    }

    @Test
    void consumeBatchCreatedEvent_whenEventIsConsumed_thenCallAdapter() {
        final PreziusBatchCreatedEvent event = this.batchCreatedEventGenerator.generate();

        this.consumerUnderTest.consume(event, ack);

        final ArgumentCaptor<Consumer<AvroMessage>> argumentCaptor = ArgumentCaptor.forClass(Consumer.class);
        verify(messageConsumer).consumeWithErrorHandling(argumentCaptor.capture(), any(), eq(ack));
        argumentCaptor.getValue().accept(event);
        verify(preziusBatchCreatedEventAdapter).process(event);
    }

    @Test
    void consumeBatchCancelledEvent_whenEventIsConsumed_thenDeleteByPositionIdIsCalledByEveryExamService() {
        final PreziusBatchCancelledEvent event = this.batchCancelledEventGenerator.generate();

        this.consumerUnderTest.consume(event, ack);

        final ArgumentCaptor<Consumer<AvroMessage>> argumentCaptor = ArgumentCaptor.forClass(Consumer.class);
        verify(messageConsumer).consumeWithErrorHandling(argumentCaptor.capture(), any(), eq(ack));
        argumentCaptor.getValue().accept(event);
        verify(preziusBatchCancelledEventAdapter).process(event);
    }

    @Test
    void consumeBatchModifiedEvent_whenEventIsConsumed_thenSetPositionOfHallmarkingToDone() {
        final PreziusBatchModifiedEvent event = this.batchModifiedEventGenerator.generate();

        this.consumerUnderTest.consume(event, ack);

        final ArgumentCaptor<Consumer<AvroMessage>> argumentCaptor = ArgumentCaptor.forClass(Consumer.class);
        verify(messageConsumer).consumeWithErrorHandling(argumentCaptor.capture(), any(), eq(ack));
        argumentCaptor.getValue().accept(event);
        verify(preziusBatchModifiedEventAdapter).process(event);
    }

    @Test
    void consumeComplaintUpdatedEvent_whenEventIsConsumed_thenSetPositionOfHallmarkingToDone() {
        final PreziusComplaintUpdatedEvent event = this.complaintUpdatedEvent.generate();

        this.consumerUnderTest.consume(event, ack);

        final ArgumentCaptor<Consumer<AvroMessage>> argumentCaptor = ArgumentCaptor.forClass(Consumer.class);
        verify(messageConsumer).consumeWithErrorHandling(argumentCaptor.capture(), any(), eq(ack));
        argumentCaptor.getValue().accept(event);
        verify(preziusComplaintUpdatedEventAdapter).process(event);
    }
}
