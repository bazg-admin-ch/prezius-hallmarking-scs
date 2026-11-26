package ch.admin.bazg.prezius.hallmarking.generator.event;

import ch.admin.bazg.prezius.ComplaintUpdatedOrderReference;
import ch.admin.bazg.prezius.OrderReference;
import ch.admin.bazg.prezius.PositionReference;
import ch.admin.bazg.prezius.PreziusComplaintUpdatedEvent;
import ch.admin.bazg.prezius.PreziusComplaintUpdatedEventReferences;
import org.jeasy.random.EasyRandom;
import org.jeasy.random.EasyRandomParameters;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.function.Consumer;

@Component
public class PreziusComplaintUpdatedEventGenerator {

    private final EasyRandom randomGenerator;

    public PreziusComplaintUpdatedEventGenerator() {
        final EasyRandomParameters parameters = new EasyRandomParameters();
        parameters.collectionSizeRange(0, 0);
        parameters.stringLengthRange(5, 9);
        this.randomGenerator = new EasyRandom(parameters);
    }

    public PreziusComplaintUpdatedEvent generate() {
        return generate(null);
    }

    public PreziusComplaintUpdatedEvent generate(final Consumer<PreziusComplaintUpdatedEventReferences> eventConsumer) {
        final PreziusComplaintUpdatedEvent complaintUpdatedEvent = this.randomGenerator.nextObject(PreziusComplaintUpdatedEvent.class);

        complaintUpdatedEvent.setReferences(PreziusComplaintUpdatedEventReferences.newBuilder()
                .setOrderRef(ComplaintUpdatedOrderReference.newBuilder()
                        .setOrderId("orderId")
                        .setOrderBusinessId("orderBusinessId")
                        .build())
                .setOrderReference(OrderReference.newBuilder().setOrderId("orderId").build())
                .setPositionReference(
                        PositionReference.newBuilder().setPositionId(UUID.randomUUID().toString()).build())
                .build());

        if (eventConsumer != null) {
            eventConsumer.accept(complaintUpdatedEvent.getReferences());
        }
        return complaintUpdatedEvent;
    }
}
