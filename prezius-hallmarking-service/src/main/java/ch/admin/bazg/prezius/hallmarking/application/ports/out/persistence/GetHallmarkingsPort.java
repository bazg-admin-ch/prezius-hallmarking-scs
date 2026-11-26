package ch.admin.bazg.prezius.hallmarking.application.ports.out.persistence;

import ch.admin.bazg.prezius.hallmarking.domain.Hallmarking;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public interface GetHallmarkingsPort {

    List<Hallmarking> findByPositionId(UUID positionId);
    List<Hallmarking> findByOrderBusinessId(String orderBusinessId);
    Map<UUID, List<Hallmarking>> findByOrderIdPerPosition(UUID orderId);
    Optional<Hallmarking> findLastModifiedHallmarkingByOrderBusinessId(String orderBusinessId);
    Optional<Hallmarking> findById(UUID hallmarkingId);
}
