package ch.admin.bazg.prezius.hallmarking.application.implementation.deletehallmarking;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.hallmarking.application.ports.in.usecase.DeleteHallmarkingUseCase;
import ch.admin.bazg.prezius.hallmarking.application.ports.out.persistence.DeleteHallmarkingsPort;
import ch.admin.bazg.prezius.hallmarking.application.ports.out.persistence.GetHallmarkingsPort;
import ch.admin.bazg.prezius.hallmarking.application.service.PositionContextAccessibilityService;
import ch.admin.bazg.prezius.hallmarking.domain.Hallmarking;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Transactional
@Component
@RequiredArgsConstructor
@Slf4j
class DeleteHallmarkingHandler implements DeleteHallmarkingUseCase {

    private final GetHallmarkingsPort getHallmarkingsPort;
    private final PositionContextAccessibilityService positionContextAccessibilityService;
    private final DeleteHallmarkingsPort deleteHallmarkingsPort;

    @Override
    public void process(final UUID hallmarkingId, final AuthorizationInfo authorizationInfo) {
        final Hallmarking hallmarkingToDelete = getHallmarkingsPort.findById(hallmarkingId).orElseThrow(EntityNotFoundException::new);
        positionContextAccessibilityService.validateAccessibility(hallmarkingToDelete.getPositionContext(), authorizationInfo);
        deleteHallmarkingsPort.deleteById(hallmarkingId);
        log.info("Hallmarking {} for position {} was deleted.", hallmarkingId, hallmarkingToDelete.getPositionContext().getPositionId());
    }
}
