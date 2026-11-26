package ch.admin.bazg.prezius.hallmarking.adapter.out.jpa;

import ch.admin.bazg.prezius.hallmarking.application.ports.out.persistence.DeleteHallmarkingsPort;
import ch.admin.bazg.prezius.hallmarking.application.ports.out.persistence.GetHallmarkingsPort;
import ch.admin.bazg.prezius.hallmarking.application.ports.out.persistence.StoreHallmarkingPort;
import ch.admin.bazg.prezius.hallmarking.domain.Hallmarking;
import ch.admin.bit.jeap.db.tx.TransactionalReadReplica;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static java.util.stream.Collectors.groupingBy;

@Component
@RequiredArgsConstructor
@Transactional
class HallmarkingsJpaAdapter implements GetHallmarkingsPort, DeleteHallmarkingsPort, StoreHallmarkingPort {

    private final HallmarkingRepository hallmarkingRepository;

    @Override
    @TransactionalReadReplica
    public List<Hallmarking> findByPositionId(final UUID positionId) {
        return this.hallmarkingRepository.findByPositionContextPositionId(positionId);
    }

    @Override
    @TransactionalReadReplica
    public List<Hallmarking> findByOrderBusinessId(final String orderBusinessId) {
        return this.hallmarkingRepository.findByPositionContextOrderBusinessId(orderBusinessId);
    }

    @Override
    @TransactionalReadReplica
    public Map<UUID, List<Hallmarking>> findByOrderIdPerPosition(final UUID orderId) {
        return this.hallmarkingRepository.findByPositionContextOrderId(orderId)
                                         .stream()
                                         .collect(groupingBy(hallmarking -> hallmarking.getPositionContext().getPositionId()));
    }

    @Override
    @TransactionalReadReplica
    public Optional<Hallmarking> findLastModifiedHallmarkingByOrderBusinessId(final String orderBusinessId) {
        return this.hallmarkingRepository.findLastModifiedByOrderBusinessId(orderBusinessId);
    }

    @Override
    @TransactionalReadReplica
    public Optional<Hallmarking> findById(final UUID hallmarkingId) {
        return this.hallmarkingRepository.findById(hallmarkingId);
    }

    @Override
    public void deleteAllByPositionId(final UUID positionId) {
        hallmarkingRepository.deleteAllByPositionContextPositionId(positionId);
    }

    @Override
    public void deleteById(final UUID hallmarkingId) {
        hallmarkingRepository.deleteById(hallmarkingId);
    }

    @Override
    public Hallmarking store(final Hallmarking hallmarking) {
        return hallmarkingRepository.save(hallmarking);
    }
}
