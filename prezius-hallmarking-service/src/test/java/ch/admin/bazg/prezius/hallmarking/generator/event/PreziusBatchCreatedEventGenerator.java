package ch.admin.bazg.prezius.hallmarking.generator.event;

import ch.admin.bazg.prezius.PreziusBatchCreatedEvent;
import ch.admin.bazg.prezius.PreziusBatchCreatedEventReferences;
import org.jeasy.random.EasyRandom;
import org.jeasy.random.EasyRandomParameters;
import org.jeasy.random.FieldPredicates;

import java.util.function.Consumer;

public class PreziusBatchCreatedEventGenerator {

    private final EasyRandom randomGenerator;

    public PreziusBatchCreatedEventGenerator() {
        final EasyRandomParameters parameters = new EasyRandomParameters();
        parameters.collectionSizeRange(0, 0);
        parameters.stringLengthRange(5, 9);
        parameters.excludeField(FieldPredicates.named("references"));
        this.randomGenerator = new EasyRandom(parameters);
    }

    public PreziusBatchCreatedEvent generate() {
        return generate(null);
    }

    public PreziusBatchCreatedEvent generate(final Consumer<PreziusBatchCreatedEventReferences> eventConsumer) {
        final var preziusBatchCreatedEvent = this.randomGenerator.nextObject(PreziusBatchCreatedEvent.class);
        final var references = this.randomGenerator.nextObject(PreziusBatchCreatedEventReferences.class);
        preziusBatchCreatedEvent.setReferences(references);
        if (eventConsumer != null) {
            eventConsumer.accept(preziusBatchCreatedEvent.getReferences());
        }
        return preziusBatchCreatedEvent;
    }
}
