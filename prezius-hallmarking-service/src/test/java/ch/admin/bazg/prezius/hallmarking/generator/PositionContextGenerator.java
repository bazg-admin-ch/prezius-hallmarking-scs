package ch.admin.bazg.prezius.hallmarking.generator;

import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.hallmarking.domain.PositionContext;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.function.Function;


@Component
@NoArgsConstructor
public class PositionContextGenerator {

    public PositionContext generate() {
        return this.generate(null);
    }

    public PositionContext generate(Function<PositionContext.PositionContextBuilder, PositionContext.PositionContextBuilder> positionContextDecorator) {
        final var positionContext = PositionContext.createNew(
                UUID.randomUUID(), UUID.randomUUID(),
                "BUSINESS_ID", ControlOffice.BASC
        );
        if (positionContextDecorator != null) {
            return positionContextDecorator.apply(positionContext.toBuilder()).build();
        }
        return positionContext;
    }
}