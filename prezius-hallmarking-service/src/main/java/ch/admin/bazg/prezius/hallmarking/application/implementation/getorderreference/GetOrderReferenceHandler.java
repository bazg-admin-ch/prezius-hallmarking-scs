package ch.admin.bazg.prezius.hallmarking.application.implementation.getorderreference;

import ch.admin.bazg.prezius.hallmarking.application.ports.in.query.GetOrderReferenceQuery;
import ch.admin.bazg.prezius.hallmarking.application.ports.out.persistence.GetPositionContextPort;
import ch.admin.bazg.prezius.hallmarking.domain.exception.PositionContextNotFoundException;
import ch.admin.bit.jeap.db.tx.TransactionalReadReplica;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@TransactionalReadReplica
@RequiredArgsConstructor
class GetOrderReferenceHandler implements GetOrderReferenceQuery {

    private final GetPositionContextPort getPositionContextPort;

    @Override
    public OrderReference getOrderReference(final String orderIdOrOrderBusinessId) {

        if (isUUID(orderIdOrOrderBusinessId)) {
            final UUID orderId = UUID.fromString(orderIdOrOrderBusinessId);
            final String orderBusinessId = getPositionContextPort.findOrderBusinessIdByOrderId(orderId)
                                                                 .orElseThrow(() -> new PositionContextNotFoundException(orderIdOrOrderBusinessId));

            return new OrderReference(orderId, orderBusinessId);
        }

        final UUID orderId = getPositionContextPort.findOrderIdByOrderBusinessId(orderIdOrOrderBusinessId)
                                                   .orElseThrow(() -> new PositionContextNotFoundException(orderIdOrOrderBusinessId));
        return new OrderReference(orderId, orderIdOrOrderBusinessId);
    }

    private boolean isUUID(final String uuidToCheck) {
        try {
            UUID.fromString(uuidToCheck);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
