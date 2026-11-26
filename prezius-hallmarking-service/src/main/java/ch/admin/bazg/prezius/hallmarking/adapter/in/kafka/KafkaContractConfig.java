package ch.admin.bazg.prezius.hallmarking.adapter.in.kafka;

import ch.admin.bazg.prezius.PreziusBatchCancelledEvent;
import ch.admin.bazg.prezius.PreziusBatchCreatedEvent;
import ch.admin.bazg.prezius.PreziusBatchModifiedEvent;
import ch.admin.bazg.prezius.PreziusComplaintUpdatedEvent;
import ch.admin.bit.jeap.messaging.annotations.JeapMessageConsumerContracts;
import org.springframework.context.annotation.Configuration;

@JeapMessageConsumerContracts({
        PreziusBatchCancelledEvent.TypeRef.class,
        PreziusBatchCreatedEvent.TypeRef.class,
        PreziusBatchModifiedEvent.TypeRef.class,
        PreziusComplaintUpdatedEvent.TypeRef.class
})
@Configuration
class KafkaContractConfig {
}