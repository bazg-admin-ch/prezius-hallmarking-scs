package ch.admin.bazg.prezius.hallmarking.application.service;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.hallmarking.domain.PositionContext;
import ch.admin.bazg.prezius.hallmarking.domain.exception.PositionContextNotFoundException;
import ch.admin.bazg.prezius.hallmarking.application.ports.out.persistence.GetPositionContextPort;
import ch.admin.bit.jeap.db.tx.TransactionalReadReplica;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class PositionContextAccessibilityService {

    private final GetPositionContextPort getPositionContextPort;

    @TransactionalReadReplica
    public void validateAccessibility(final PositionContext positionContext, final AuthorizationInfo authorizationInfo) {
        if (positionContext == null) {
            throw new PositionContextNotFoundException("");
        }
        this.validatedAccessibility(positionContext.getOrderBusinessId(), positionContext.getControlOffice(), authorizationInfo);
    }

    @TransactionalReadReplica
    public void validateAccessibilityByPositionId(final UUID positionId, final AuthorizationInfo authorizationInfo) {
        getPositionContextPort.findByPositionId(positionId)
                .map(retrievedPositionContext -> validatedAccessibility(
                        retrievedPositionContext.getOrderBusinessId(),
                        retrievedPositionContext.getControlOffice(), authorizationInfo))
                .ifPresentOrElse(
                        ignore -> {},
                        () -> {
                            throw new PositionContextNotFoundException(positionId);
                        }
                );
    }

    @TransactionalReadReplica
    public void validateAccessibilityByOrderBusinessId(final String orderBusinessId, final AuthorizationInfo authorizationInfo) {
        getPositionContextPort.findControlOfficeByOrderBusinessId(orderBusinessId)
                .map(retrievedControlOffice -> validatedAccessibility(orderBusinessId, retrievedControlOffice, authorizationInfo))
                .ifPresentOrElse(
                        ignore -> {},
                        () -> {
                            throw new PositionContextNotFoundException(orderBusinessId);
                        }
                );
    }

    private boolean validatedAccessibility(final String orderBusinessId, final ControlOffice retrievedControlOffice, final AuthorizationInfo authorizationInfo) {
        if (!authorizationInfo.isAllowedToAccess(
                retrievedControlOffice.getTenant(),
                null, null)) {
            throw new AccessDeniedException("Authenticated user is not allowed to access positionContext with order %s".formatted(orderBusinessId));
        }
        return true;
    }
}

