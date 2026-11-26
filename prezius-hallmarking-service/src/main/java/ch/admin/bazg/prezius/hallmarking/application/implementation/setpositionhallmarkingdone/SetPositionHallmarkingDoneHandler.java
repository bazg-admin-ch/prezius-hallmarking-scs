package ch.admin.bazg.prezius.hallmarking.application.implementation.setpositionhallmarkingdone;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.hallmarking.application.ports.in.usecase.SetPositionHallmarkingDoneUseCase;
import ch.admin.bazg.prezius.hallmarking.application.ports.out.message.PublishTransactionalEventsPort;
import ch.admin.bazg.prezius.hallmarking.application.service.PositionContextAccessibilityService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Transactional
@Component
@RequiredArgsConstructor
class SetPositionHallmarkingDoneHandler implements SetPositionHallmarkingDoneUseCase {

    private final PositionContextAccessibilityService positionContextAccessibilityService;
    private final PublishTransactionalEventsPort publishTransactionalEventsPort;

    @Override
    public void process(final UUID positionId, final AuthorizationInfo authorizationInfo) {
        positionContextAccessibilityService.validateAccessibilityByPositionId(positionId, authorizationInfo);
        publishTransactionalEventsPort.sendPositionHallmarkingDoneEvent(positionId);
    }
}
