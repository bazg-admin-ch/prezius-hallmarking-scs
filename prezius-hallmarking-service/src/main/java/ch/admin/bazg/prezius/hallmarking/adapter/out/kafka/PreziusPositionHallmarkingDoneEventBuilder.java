package ch.admin.bazg.prezius.hallmarking.adapter.out.kafka;

import ch.admin.bazg.prezius.PositionReference;
import ch.admin.bazg.prezius.PreziusPositionHallmarkingDoneEvent;
import ch.admin.bazg.prezius.PreziusPositionHallmarkingDoneEventReferences;
import ch.admin.bit.jeap.domainevent.avro.AvroDomainEventBuilder;
import ch.admin.bit.jeap.messaging.avro.AvroMessageBuilderException;
import lombok.Getter;

import java.util.UUID;

@Getter
class PreziusPositionHallmarkingDoneEventBuilder extends AvroDomainEventBuilder<PreziusPositionHallmarkingDoneEventBuilder, PreziusPositionHallmarkingDoneEvent> {
    public static final String TOPIC_NAME = "prezius-position-hallmarking-done-event";
    private final String systemName = "PREZIUS";
    private final String serviceName = "prezius-hallmarking-scs";
    private final String eventName = "PreziusPositionHallmarkingDoneEvent";

    private UUID positionId;

    private PreziusPositionHallmarkingDoneEventBuilder() {
        super(PreziusPositionHallmarkingDoneEvent::new);
    }

    public static PreziusPositionHallmarkingDoneEventBuilder create() {
        return new PreziusPositionHallmarkingDoneEventBuilder();
    }
    public PreziusPositionHallmarkingDoneEventBuilder positionId(UUID positionId) {
        this.positionId = positionId;
        return this;
    }

    @Override
    protected PreziusPositionHallmarkingDoneEventBuilder self() {
        return this;
    }

    @Override
    public PreziusPositionHallmarkingDoneEvent build() {
        if (this.positionId == null) {
            throw AvroMessageBuilderException.propertyNull("PreziusValidationUpdatedEvent.positionId");
        }
        PositionReference positionReference = PositionReference.newBuilder()
                .setPositionId(positionId.toString())
                .build();
        PreziusPositionHallmarkingDoneEventReferences references = PreziusPositionHallmarkingDoneEventReferences.newBuilder()
                .setPositionReference(positionReference)
                .build();
        setReferences(references);
        return super.build();
    }
}
