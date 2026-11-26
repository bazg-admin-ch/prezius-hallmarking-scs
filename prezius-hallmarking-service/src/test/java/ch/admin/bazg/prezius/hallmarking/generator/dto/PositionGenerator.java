package ch.admin.bazg.prezius.hallmarking.generator.dto;

import ch.admin.bazg.prezius.hallmarking.domain.valueobject.Position;
import org.jeasy.random.EasyRandom;
import org.jeasy.random.EasyRandomParameters;
import org.jeasy.random.FieldPredicates;
import org.springframework.stereotype.Component;

import java.util.function.Consumer;

@Component
public class PositionGenerator {
    private final EasyRandom randomGenerator;

    public PositionGenerator() {
        final EasyRandomParameters parameters = new EasyRandomParameters();
        parameters.excludeField(FieldPredicates.named("id"));
        parameters.collectionSizeRange(0, 0);
        parameters.stringLengthRange(5, 9);
        this.randomGenerator = new EasyRandom(parameters);
    }

    /**
     * @return randomized PositionDto object
     */
    public Position generate() {
        return this.generate(null);
    }

    /**
     * @param positionDtoDecorator to allow setting specific values for certain properties
     *
     * @return randomized PositionDto object
     */
    public Position generate(final Consumer<Position> positionDtoDecorator) {
        final Position position = this.randomGenerator.nextObject(Position.class);

        if(positionDtoDecorator != null) {
            positionDtoDecorator.accept(position);
        }

        return position;
    }
}
