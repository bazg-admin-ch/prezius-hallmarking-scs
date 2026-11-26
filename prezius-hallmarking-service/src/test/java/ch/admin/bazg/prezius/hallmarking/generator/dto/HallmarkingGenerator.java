package ch.admin.bazg.prezius.hallmarking.generator.dto;

import ch.admin.bazg.prezius.hallmarking.domain.Hallmarking;
import ch.admin.bazg.prezius.hallmarking.generator.PositionContextGenerator;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.function.Function;

@Component
@NoArgsConstructor
public class HallmarkingGenerator {

    private final PositionContextGenerator positionContextGenerator = new PositionContextGenerator();

    public Hallmarking generate() {
        return this.generate(null);
    }

    public Hallmarking generate(final Function<Hallmarking.HallmarkingBuilder, Hallmarking.HallmarkingBuilder> hallmarkingDecorator) {

        final var hallmarking = Hallmarking.createNew(
                Hallmarking.HallmarkingType.DOUBLE, Hallmarking.HallmarkingMethod.MECHANICAL,
                "toolReference", positionContextGenerator.generate()
        );
        if (hallmarkingDecorator != null) {
            return hallmarkingDecorator.apply(hallmarking.toBuilder()).build();
        }
        return hallmarking;
    }

}
