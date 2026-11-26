package ch.admin.bazg.prezius.hallmarking.application.implementation.createhallmarking;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.hallmarking.application.ports.in.usecase.CreateHallmarkingUseCase;
import ch.admin.bazg.prezius.hallmarking.application.ports.out.persistence.GetPositionContextPort;
import ch.admin.bazg.prezius.hallmarking.application.ports.out.persistence.StorePositionContextPort;
import ch.admin.bazg.prezius.hallmarking.domain.Hallmarking;
import ch.admin.bazg.prezius.hallmarking.domain.PositionContext;
import ch.admin.bazg.prezius.hallmarking.domain.exception.PositionContextNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Transactional
@Component
@RequiredArgsConstructor
@Slf4j
class CreateHallmarkingHandler implements CreateHallmarkingUseCase {

    private final GetPositionContextPort getPositionContextPort;
    private final StorePositionContextPort storePositionContextPort;

    @Override
    public Hallmarking process(final Input input) {
        final PositionContext foundPositionContext = this.getAccessiblePositionContext(input.positionId(), input.authorizationInfo());
        final Hallmarking newHallmarking = Hallmarking.createNew(
                input.hallmarkingType(), input.hallmarkingMethod(), input.hallmarkingToolReference(), foundPositionContext
        );
        foundPositionContext.getHallmarkings().add(newHallmarking);
        storePositionContextPort.store(foundPositionContext);

        log.info("New hallmarking was saved for position {} and order {}", input.positionId(), foundPositionContext.getOrderBusinessId());
        return newHallmarking;
    }

    private PositionContext getAccessiblePositionContext(final UUID positionId, final AuthorizationInfo authorizationInfo) {
        return getPositionContextPort.findByPositionId(positionId)
                .filter(retrievedPositionContext -> validatedAccessibility(retrievedPositionContext, authorizationInfo))
                .orElseThrow(() -> new PositionContextNotFoundException(positionId));
    }

    private boolean validatedAccessibility(final PositionContext retrievedPositionContext, final AuthorizationInfo authorizationInfo) {
        if (!authorizationInfo.isAllowedToAccess(
                retrievedPositionContext.getControlOffice().getTenant(),
                null, null)) {
            throw new AccessDeniedException(
                    "Authenticated user is not allowed to access position context %s".formatted(retrievedPositionContext.getPositionId()));
        }
        return true;
    }
}
