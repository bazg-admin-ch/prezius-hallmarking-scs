package ch.admin.bazg.prezius.hallmarking.application.implementation.createnewpositioncontext;

import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.hallmarking.application.ports.in.usecase.CreatePositionContextUseCase;
import ch.admin.bazg.prezius.hallmarking.testenvironment.ITBase;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.Assert.assertThrows;

@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@Transactional
class CreateNewPositionContextHandlerIT extends ITBase {

    private final CreatePositionContextHandler handlerUnderTest;
    private static final String SUPPORTED_ORDER_TYPE = "HALLMARKING";

    @Test
    void whenInputIsValid_thenCreateNewPositionContext() {
        final var input = new CreatePositionContextUseCase.Input(
                UUID.randomUUID(), UUID.randomUUID(), "boId",
                ControlOffice.BASC, SUPPORTED_ORDER_TYPE
        );

        handlerUnderTest.process(input);

        final var foundPositionContext = positionContextRepository.findById(input.positionId());
        assertThat(foundPositionContext).isPresent();
        assertThat(foundPositionContext.get().getPositionId()).isEqualTo(input.positionId());
        assertThat(foundPositionContext.get().getOrderId()).isEqualTo(input.orderId());
        assertThat(foundPositionContext.get().getOrderBusinessId()).isEqualTo(input.orderBusinessId());
        assertThat(foundPositionContext.get().getControlOffice()).isEqualTo(input.controlOffice());
        assertThat(foundPositionContext.get().getCreationDate())
                .isBefore(LocalDateTime.now().plusSeconds(1))
                .isAfter(LocalDateTime.now().minusMinutes(1));
        assertThat(foundPositionContext.get().getHallmarkings()).isEmpty();
    }

    @Test
    void whenPositionIdIsNull_thenThrowException() {
        final var input = new CreatePositionContextUseCase.Input(
                null, UUID.randomUUID(), "boId",
                ControlOffice.BASC, SUPPORTED_ORDER_TYPE
        );

        assertThrows(ConstraintViolationException.class, () -> handlerUnderTest.process(input));
    }

    @Test
    void whenOrderIdIsNull_thenThrowException() {
        final var input = new CreatePositionContextUseCase.Input(
                UUID.randomUUID(), null, "boId",
                ControlOffice.BASC, SUPPORTED_ORDER_TYPE
        );

        assertThrows(ConstraintViolationException.class, () -> handlerUnderTest.process(input));
    }

    @Test
    void whenOrderBusinessIdIsNull_thenThrowException() {
        final var input = new CreatePositionContextUseCase.Input(
                UUID.randomUUID(), UUID.randomUUID(), null,
                ControlOffice.BASC, SUPPORTED_ORDER_TYPE
        );

        assertThrows(ConstraintViolationException.class, () -> handlerUnderTest.process(input));
    }

    @Test
    void whenControlOfficeNull_thenThrowException() {
        final var input = new CreatePositionContextUseCase.Input(
                UUID.randomUUID(), UUID.randomUUID(), "boId",
                null, SUPPORTED_ORDER_TYPE
        );

        assertThrows(ConstraintViolationException.class, () -> handlerUnderTest.process(input));
    }

    @Test
    void whenTypeIsNotHallmarking_thenDoNothing() {
        final var input = new CreatePositionContextUseCase.Input(
                UUID.randomUUID(), UUID.randomUUID(), "boId",
                ControlOffice.BASC, "other"
        );

        handlerUnderTest.process(input);

        final var foundPositionContext = positionContextRepository.findById(input.positionId());
        assertThat(foundPositionContext).isEmpty();
    }

    @Test
    void whenInputIsNull_thenThrowException() {
        assertThrows(ConstraintViolationException.class, () -> handlerUnderTest.process(null));
    }

}