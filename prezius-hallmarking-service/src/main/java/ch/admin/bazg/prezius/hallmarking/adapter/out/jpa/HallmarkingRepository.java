package ch.admin.bazg.prezius.hallmarking.adapter.out.jpa;

import ch.admin.bazg.prezius.hallmarking.domain.Hallmarking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
@Repository
public interface HallmarkingRepository extends JpaRepository<Hallmarking, UUID> {

    List<Hallmarking> findByPositionContextOrderBusinessId(String orderBusinessId);
    List<Hallmarking> findByPositionContextOrderId(UUID orderId);
    List<Hallmarking> findByPositionContextPositionId(UUID positionId);

    @Query(value = """
            select h from Hallmarking h
            left join h.positionContext pc
            where pc.orderBusinessId = :orderBusinessId
            order by h.auditMetadata.modifiedDate desc
            limit 1
            """)
    Optional<Hallmarking> findLastModifiedByOrderBusinessId(String orderBusinessId);

    void deleteAllByPositionContextPositionId(UUID positionId);
}
