package ch.admin.bazg.prezius.hallmarking.adapter.out.kafka;

import ch.admin.bazg.prezius.PreziusPositionHallmarkingDoneEvent;
import ch.admin.bit.jeap.messaging.annotations.JeapMessageProducerContracts;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.context.annotation.Configuration;

@JeapMessageProducerContracts({
        PreziusPositionHallmarkingDoneEvent.TypeRef.class
})
@Configuration
@NoArgsConstructor(access = AccessLevel.PACKAGE)
class KafkaProducerContractConfig {}
