package ch.admin.bazg.prezius.hallmarking.generator.event;

import ch.admin.bazg.prezius.BatchModifiedOrderReference;
import ch.admin.bazg.prezius.BatchReference;
import ch.admin.bazg.prezius.OrderReference;
import ch.admin.bazg.prezius.PreziusBatchModifiedEvent;
import ch.admin.bazg.prezius.PreziusBatchModifiedEventReferences;
import org.jeasy.random.EasyRandom;
import org.jeasy.random.EasyRandomParameters;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.function.Consumer;

@Component
public class PreziusBatchModifiedEventGenerator {

    final EasyRandom randomGenerator;

    public PreziusBatchModifiedEventGenerator() {
        final EasyRandomParameters parameters = new EasyRandomParameters();
        parameters.collectionSizeRange(0, 0);
        parameters.stringLengthRange(5, 9);
        this.randomGenerator = new EasyRandom(parameters);
    }

    public PreziusBatchModifiedEvent generate() {
        return generate(null);
    }

    public PreziusBatchModifiedEvent generate(final Consumer<PreziusBatchModifiedEventReferences> eventConsumer) {
        final String orderBusinessId = "240702-PMHM-03-491479";
        final PreziusBatchModifiedEvent batchModifiedEvent = this.randomGenerator.nextObject(PreziusBatchModifiedEvent.class);

        batchModifiedEvent.setReferences(
                PreziusBatchModifiedEventReferences.newBuilder()
                        .setOrderReference(OrderReference.newBuilder().setOrderId(orderBusinessId).build())
                        .setBatchReference(BatchReference.newBuilder().setBatchId(UUID.randomUUID().toString()).build())
                        .setOrderRef(BatchModifiedOrderReference.newBuilder()
                                .setOrderId(orderBusinessId)
                                .setOrderBusinessId(orderBusinessId)
                                .build()
                        )
                        .build()
        );

        if (eventConsumer != null) {
            eventConsumer.accept(batchModifiedEvent.getReferences());
        }
        return batchModifiedEvent;
    }
}
