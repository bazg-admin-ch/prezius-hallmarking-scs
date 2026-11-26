package ch.admin.bazg.prezius.hallmarking.application.implementation.deletepositioncontext;

import ch.admin.bazg.prezius.hallmarking.domain.Hallmarking;
import ch.admin.bazg.prezius.hallmarking.domain.PositionContext;
import ch.admin.bazg.prezius.hallmarking.testenvironment.ITBase;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.Assert.assertThrows;

@RequiredArgsConstructor(onConstructor = @__(@Autowired))
class DeleteHallmarkingsAndPositionContextHandlerIT extends ITBase {

    private final DeleteHallmarkingsAndPositionContextHandler handlerUnderTest;
    private static final String SUPPORTED_ORDER_TYPE = "HALLMARKING";

    @Test
    void whenInputIsValid_thenDeletePositionContext() {
        final Hallmarking hallmarking1 = this.hallmarkingGenerator.generate();
        final Hallmarking hallmarking2 = this.hallmarkingGenerator.generate();
        final PositionContext positionContextToDelete = this.storageHelper.store(this.positionContextGenerator.generate(pc -> pc
                .positionId(UUID.randomUUID())
                .hallmarkings(List.of(hallmarking1, hallmarking2))
        ));
        final Hallmarking hallmarkingShouldNotBeDeleted = this.hallmarkingGenerator.generate();
        final PositionContext positionContextShouldNotBeDeleted = this.storageHelper.store(this.positionContextGenerator.generate(pc -> pc
                .positionId(UUID.randomUUID())
                .hallmarkings(List.of(hallmarkingShouldNotBeDeleted))
        ));

        handlerUnderTest.process(positionContextToDelete.getPositionId(), SUPPORTED_ORDER_TYPE);

        final var foundPositionContexts = positionContextRepository.findAll();
        final var foundHallmarkings = hallmarkingRepository.findAll();
        assertThat(foundPositionContexts)
                .hasSize(1)
                .map(PositionContext::getPositionId)
                .contains(positionContextShouldNotBeDeleted.getPositionId())
                .doesNotContain(positionContextToDelete.getPositionId())
        ;
        assertThat(foundHallmarkings)
                .hasSize(1)
                .map(Hallmarking::getId)
                .contains(hallmarkingShouldNotBeDeleted.getId())
                .doesNotContain(hallmarking1.getId(), hallmarking2.getId());
    }

    @Test
    void whenPositionIdIsNull_thenThrowException() {
        assertThrows(ConstraintViolationException.class, () -> handlerUnderTest.process(null, SUPPORTED_ORDER_TYPE));
    }

    @Test
    void whenOrderTypeIsNotHallmarking_thenDoNotDelete() {
        final Hallmarking hallmarking = this.hallmarkingGenerator.generate();
        final PositionContext positionContext = this.storageHelper.store(this.positionContextGenerator.generate(pc -> pc
                .positionId(UUID.randomUUID())
                .hallmarkings(List.of(hallmarking))
        ));


        handlerUnderTest.process(positionContext.getPositionId(), "OTHER");

        assertThat(positionContextRepository.count()).isEqualTo(1);
        assertThat(hallmarkingRepository.count()).isEqualTo(1);
    }

}