package ch.admin.bazg.prezius.hallmarking.adapter.out.jpa;

import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.hallmarking.application.ports.out.persistence.DeletePositionContextPort;
import ch.admin.bazg.prezius.hallmarking.application.ports.out.persistence.GetPositionContextPort;
import ch.admin.bazg.prezius.hallmarking.application.ports.out.persistence.StorePositionContextPort;
import ch.admin.bazg.prezius.hallmarking.domain.PositionContext;
import ch.admin.bit.jeap.db.tx.TransactionalReadReplica;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Transactional
class PositionContextJpaAdapter implements StorePositionContextPort, DeletePositionContextPort, GetPositionContextPort {

    private final PositionContextRepository positionContextRepository;
    private final HallmarkingRepository hallmarkingRepository;

    @Override
    public void delete(final UUID positionId) {
        positionContextRepository.deleteById(positionId);
    }

    @Override
    public PositionContext store(final PositionContext positionContext) {
        positionContext.getHallmarkings().forEach(h -> h.setPositionContext(positionContext));
        hallmarkingRepository.saveAll(positionContext.getHallmarkings());
        return positionContextRepository.save(positionContext);
    }

    @Override
    @TransactionalReadReplica
    public Optional<PositionContext> findByPositionId(final UUID positionId) {
        return positionContextRepository.findById(positionId);
    }

    @Override
    @TransactionalReadReplica
    public Optional<ControlOffice> findControlOfficeByOrderBusinessId(final String orderBusinessId) {
        return positionContextRepository.findFirstByOrderBusinessId(orderBusinessId)
                .map(PositionContext::getControlOffice);
    }

    @Override
    @TransactionalReadReplica
    public Optional<UUID> findOrderIdByOrderBusinessId(final String orderBusinessId) {
        return positionContextRepository.findFirstByOrderBusinessId(orderBusinessId)
                                        .map(PositionContext::getOrderId);
    }

    @Override
    @TransactionalReadReplica
    public Optional<String> findOrderBusinessIdByOrderId(final UUID orderId) {
        return positionContextRepository.findFirstByOrderId(orderId)
                                        .map(PositionContext::getOrderBusinessId);
    }
}
