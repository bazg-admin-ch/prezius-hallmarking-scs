package ch.admin.bazg.prezius.hallmarking.application.implementation.updatehallmarking;

import ch.admin.bazg.prezius.hallmarking.application.ports.in.usecase.UpdateHallmarkingUseCase;
import ch.admin.bazg.prezius.hallmarking.application.ports.out.persistence.GetHallmarkingsPort;
import ch.admin.bazg.prezius.hallmarking.application.service.PositionContextAccessibilityService;
import ch.admin.bazg.prezius.hallmarking.domain.Hallmarking;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Slf4j
@Transactional
@RequiredArgsConstructor
class UpdateHallmarkingHandler implements UpdateHallmarkingUseCase {

    private final GetHallmarkingsPort getHallmarkingsPort;
    private final PositionContextAccessibilityService positionContextAccessibilityService;

    @Override
    public Hallmarking process(final Input input) {
        final Hallmarking hallmarkingToUpdate = getHallmarkingsPort.findById(input.hallmarkingId())
                                                                   .orElseThrow(EntityNotFoundException::new);
        positionContextAccessibilityService.validateAccessibility(hallmarkingToUpdate.getPositionContext(), input.authorizationInfo());
        hallmarkingToUpdate.update(input.hallmarkingType(), input.hallmarkingMethod(), input.hallmarkingToolReference());
        log.info("Hallmarking {} was updated for position {} and order {}",
                 hallmarkingToUpdate.getId(),
                 hallmarkingToUpdate.getPositionContext().getPositionId(),
                 hallmarkingToUpdate.getPositionContext().getOrderId());
        return hallmarkingToUpdate;
    }
}
