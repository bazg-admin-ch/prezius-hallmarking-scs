package ch.admin.bazg.prezius.hallmarking.application.implementation.createnewpositioncontext;

import ch.admin.bazg.prezius.hallmarking.application.ports.in.usecase.CreatePositionContextUseCase;
import ch.admin.bazg.prezius.hallmarking.application.ports.out.persistence.StorePositionContextPort;
import ch.admin.bazg.prezius.hallmarking.domain.PositionContext;
import ch.admin.bazg.prezius.hallmarking.domain.domainservice.OrderTypeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Transactional
@Component
@RequiredArgsConstructor
@Slf4j
class CreatePositionContextHandler implements CreatePositionContextUseCase {

    private final StorePositionContextPort storePositionContextPort;

    @Override
    public void process(final Input input) {
        if(!OrderTypeService.isSupportedOrderType(input.orderType())) {
            return;
        }
        final PositionContext newPositionContext = PositionContext.createNew(
                input.positionId(), input.orderId(), input.orderBusinessId(),
                input.controlOffice()
        );

        storePositionContextPort.store(newPositionContext);

        log.info("PositionContext for position {} and order {} was saved.", input.positionId(), input.orderBusinessId());
    }
}
