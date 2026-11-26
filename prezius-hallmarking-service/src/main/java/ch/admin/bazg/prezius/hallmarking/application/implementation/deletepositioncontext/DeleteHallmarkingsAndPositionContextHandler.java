package ch.admin.bazg.prezius.hallmarking.application.implementation.deletepositioncontext;

import ch.admin.bazg.prezius.hallmarking.application.ports.in.usecase.DeleteHallmarkingsAndPositionContextUseCase;
import ch.admin.bazg.prezius.hallmarking.application.ports.out.persistence.DeleteHallmarkingsPort;
import ch.admin.bazg.prezius.hallmarking.application.ports.out.persistence.DeletePositionContextPort;
import ch.admin.bazg.prezius.hallmarking.domain.domainservice.OrderTypeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Transactional
@Component
@RequiredArgsConstructor
@Slf4j
class DeleteHallmarkingsAndPositionContextHandler implements DeleteHallmarkingsAndPositionContextUseCase {

    private final DeletePositionContextPort deletePositionContextPort;
    private final DeleteHallmarkingsPort deleteHallmarkingsPort;

    @Override
    public void process(final UUID positionId, final String orderType) {
        if(!OrderTypeService.isSupportedOrderType(orderType)) {
            return;
        }
        deleteHallmarkingsPort.deleteAllByPositionId(positionId);
        deletePositionContextPort.delete(positionId);
        log.info("PositionContext for position {} was deleted.", positionId);
    }
}
