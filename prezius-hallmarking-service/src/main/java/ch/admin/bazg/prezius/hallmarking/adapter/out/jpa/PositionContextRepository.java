package ch.admin.bazg.prezius.hallmarking.adapter.out.jpa;

import ch.admin.bazg.prezius.hallmarking.domain.PositionContext;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface PositionContextRepository extends JpaRepository<PositionContext, UUID> {

    Optional<PositionContext> findFirstByOrderBusinessId(String orderBusinessId);
    Optional<PositionContext> findFirstByOrderId(UUID orderId);
    @Query(value = """
            select p from PositionContext p left join fetch p.hallmarkings
            where p.positionId = :positionId
            """)
    Optional<PositionContext> findByPositionIdWithFetchedHallmarkings(@Param("positionId") UUID positionId);

}
