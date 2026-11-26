package ch.admin.bazg.prezius.hallmarking.application.implementation.getorderreference;


import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.hallmarking.application.ports.in.query.GetOrderReferenceQuery;
import ch.admin.bazg.prezius.hallmarking.domain.exception.PositionContextNotFoundException;
import ch.admin.bazg.prezius.hallmarking.testenvironment.ITBase;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@RequiredArgsConstructor(onConstructor = @__(@Autowired))
class GetOrderReferenceHandlerIT extends ITBase {

    private final GetOrderReferenceHandler handlerUnderTest;

    @Test
    void whenPassingOrderBusinessIdAndPositionContextExists_thenReturnOrderReference() {
        final var orderBusinessId = "orderBusinessId";
        final var orderId = UUID.randomUUID();
        this.storageHelper.store(this.positionContextGenerator.generate(pc -> pc
                                                                                .orderId(orderId)
                                                                                .orderBusinessId(orderBusinessId)
                                                                                .controlOffice(ControlOffice.BASC)
                                                                       ));

        final GetOrderReferenceQuery.OrderReference orderReference = handlerUnderTest.getOrderReference(orderBusinessId);

        assertThat(orderReference.orderBusinessId()).isEqualTo(orderBusinessId);
        assertThat(orderReference.orderId()).isEqualTo(orderId);
    }

    @Test
    void whenPassingOrderIdAndPositionContextExists_thenReturnOrderReference() {
        final var orderBusinessId = "orderBusinessId";
        final var orderId = UUID.randomUUID();
        this.storageHelper.store(this.positionContextGenerator.generate(pc -> pc
                                                                                .orderId(orderId)
                                                                                .orderBusinessId(orderBusinessId)
                                                                                .controlOffice(ControlOffice.BASC)
                                                                       ));

        final GetOrderReferenceQuery.OrderReference orderReference = handlerUnderTest.getOrderReference(orderId.toString());

        assertThat(orderReference.orderBusinessId()).isEqualTo(orderBusinessId);
        assertThat(orderReference.orderId()).isEqualTo(orderId);
    }

    @Test
    void whenPositionContextDontExistsWhenPassingOrderBusinessId_thenThrowException() {
        assertThrows(PositionContextNotFoundException.class, () -> handlerUnderTest.getOrderReference("requestedId"));
    }

    @Test
    void whenPositionContextDontExistsWhenPassingOrderId_thenThrowException() {
        assertThrows(PositionContextNotFoundException.class, () -> handlerUnderTest.getOrderReference(UUID.randomUUID().toString()));
    }

    @Test
    void whenOrderBusinessIdIsNull_thenThrowException() {
        assertThrows(ConstraintViolationException.class, () -> handlerUnderTest.getOrderReference(null));
    }
}
