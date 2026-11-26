package ch.admin.bazg.prezius.hallmarking.application.implementation.gethallmarking;

import ch.admin.bazg.prezius.common.audit.AuditMetadata;
import ch.admin.bazg.prezius.hallmarking.application.ports.in.query.GetLastModifiedHallmarkingQuery;
import ch.admin.bazg.prezius.hallmarking.domain.Hallmarking;
import ch.admin.bazg.prezius.hallmarking.testenvironment.ITBase;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@Transactional
class GetLastModifiedHallmarkingHandlerIT extends ITBase {

    private final GetLastModifiedHallmarkingQuery getLastModifiedHallmarkingQuery;
    private final String ORDER_BUSINESS_ID = "orderBusinessId";

    @Test
    void get_whenHallmarkingExistForGivenOrderBusinessId_thenReturnHallmarkingOptional() {
        final Hallmarking lastModifiedHallmarking = createHallmarkingsWithAuditData();

        final Optional<Hallmarking> foundHallmarking = this.getLastModifiedHallmarkingQuery.get(ORDER_BUSINESS_ID);

        assertThat(foundHallmarking).isPresent();
        assertThat(foundHallmarking.get().getId())
                .isEqualTo(lastModifiedHallmarking.getId());
    }

    @Test
    void get_whenHallmarkingDontExistForGivenOrderBusinessId_thenReturnEmptyOptional() {
        final Optional<Hallmarking> foundHallmarking = this.getLastModifiedHallmarkingQuery.get(ORDER_BUSINESS_ID);

        assertThat(foundHallmarking).isEmpty();
    }

    Hallmarking createHallmarkingsWithAuditData() {
        final var hallmarking1 = this.hallmarkingGenerator.generate(h -> h
                .auditMetadata(new AuditMetadata())
        );
        final var hallmarking2 = this.hallmarkingGenerator.generate(h -> h
                .auditMetadata(this.auditMetadataGenerator.generate(auditData -> auditData.setModifiedDate(LocalDateTime.now().minusSeconds(100))))
        );
        final var lastHallmarking = this.hallmarkingGenerator.generate(h -> h
                .auditMetadata(this.auditMetadataGenerator.generate(auditData -> auditData.setModifiedDate(LocalDateTime.now())))
        );
        this.storageHelper.store(this.positionContextGenerator.generate(pc -> pc
                .orderBusinessId(ORDER_BUSINESS_ID)
                .hallmarkings(List.of(hallmarking1, hallmarking2, lastHallmarking))
        ));
        return lastHallmarking;
    }
}
