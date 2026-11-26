package ch.admin.bazg.prezius.hallmarking.adapter.out.jpa;

import ch.admin.bazg.prezius.common.audit.AuditMetadata;
import ch.admin.bazg.prezius.common.audit.AuditingConfig;
import ch.admin.bazg.prezius.hallmarking.domain.Hallmarking;
import ch.admin.bazg.prezius.hallmarking.domain.PositionContext;
import ch.admin.bazg.prezius.hallmarking.generator.PositionContextGenerator;
import ch.admin.bazg.prezius.hallmarking.generator.dto.AuditMetadataGenerator;
import ch.admin.bazg.prezius.hallmarking.generator.dto.HallmarkingGenerator;
import ch.admin.bazg.prezius.hallmarking.testenvironment.ITPersistenceBase;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@Import(AuditingConfig.class)
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
class HallmarkingJpaAdapterIT extends ITPersistenceBase {

    private final HallmarkingsJpaAdapter adapterUnderTest;
    private final HallmarkingGenerator hallmarkingGenerator;
    private final PositionContextGenerator positionContextGenerator;
    private final AuditMetadataGenerator auditMetadataGenerator;
    private final HallmarkingRepository hallmarkingRepository;

    private final UUID ORDER_ID = UUID.randomUUID();
    private final String ORDER_BUSINESS_ID = "orderBusinessId";

    @Test
    void findHallmarkingByOrderBusinessId_whenHallmarkingsExistForGivenOrderBusinessId_thenReturnRelatedHallmarkingsList() {
        final Hallmarking expectedHallmarking1 = this.hallmarkingGenerator.generate();
        final Hallmarking expectedHallmarking2 = this.hallmarkingGenerator.generate();
        final Hallmarking unxpectedHallmarking = this.hallmarkingGenerator.generate();
        final PositionContext positionContext = this.storageHelper.store(this.positionContextGenerator.generate(pc -> pc
                .orderId(ORDER_ID)
                .orderBusinessId(ORDER_BUSINESS_ID)
                .hallmarkings(List.of(expectedHallmarking1, expectedHallmarking2))
        ));
        this.storageHelper.store(this.positionContextGenerator.generate(pc -> pc
                .orderId(UUID.randomUUID())
                .orderBusinessId("wrongOrderBusinessId")
                .hallmarkings(List.of(unxpectedHallmarking))
        ));

        final List<Hallmarking> foundHallmarkings = this.adapterUnderTest.findByOrderBusinessId(positionContext.getOrderBusinessId());

        assertThat(foundHallmarkings)
                .hasSize(2)
                .map(Hallmarking::getId)
                .contains(expectedHallmarking1.getId(), expectedHallmarking2.getId())
                .doesNotContain(unxpectedHallmarking.getId());
    }

    @Test
    void findHallmarkingByOrderBusinessId_whenHallmarkingsExistForGivenOrderBusinessIdButDeletionDateNotNull_thenReturnEmptyList() {

        final var deletedHallmarking1 = this.hallmarkingGenerator.generate(hallmarking -> hallmarking.deletionDate(LocalDateTime.now()));
        final var deletedHallmarking2 = this.hallmarkingGenerator.generate(hallmarking -> hallmarking.deletionDate(LocalDateTime.now()));
        final PositionContext positionContext = this.storageHelper.store(this.positionContextGenerator.generate(pc -> pc
                .orderId(ORDER_ID)
                .orderBusinessId(ORDER_BUSINESS_ID)
                .hallmarkings(List.of(deletedHallmarking1, deletedHallmarking2))
        ));

        final List<Hallmarking> foundHallmarkings = this.adapterUnderTest.findByOrderBusinessId(positionContext.getOrderBusinessId());

        assertThat(foundHallmarkings)
                .isEmpty();
    }

    @Test
    void findLastModifiedHallmarkingByOrderBusinessId_whenHallmarkingExistForOrderBusinessId_thenReceiveLastModifiedHallmarking() {
        final Hallmarking lastModifiedHallmarking = createHallmarkingsWithAuditData();

        final Optional<Hallmarking> foundHallmarking = this.adapterUnderTest.findLastModifiedHallmarkingByOrderBusinessId(ORDER_BUSINESS_ID);

        assertThat(foundHallmarking).isPresent();
        assertThat(foundHallmarking.get().getId())
                .isEqualTo(lastModifiedHallmarking.getId());
    }

    @Test
    void findLastModifiedHallmarkingByOrderBusinessId_whenHallmarkingsExistForGivenOrderBusinessIdButDeletionDateNotNull_thenReturnEmptyList() {

        final var lastHallmarking = this.hallmarkingGenerator.generate(hallmarking -> hallmarking.deletionDate(LocalDateTime.now()));
        this.storageHelper.store(this.positionContextGenerator.generate(pc -> pc
                .orderId(ORDER_ID)
                .orderBusinessId(ORDER_BUSINESS_ID)
                .hallmarkings(List.of(lastHallmarking))
        ));

        final Optional<Hallmarking> foundHallmarking = this.adapterUnderTest.findLastModifiedHallmarkingByOrderBusinessId(ORDER_BUSINESS_ID);

        assertThat(foundHallmarking)
                .isEmpty();
    }

    @Test
    void deleteAllByPositionId_whenHallmarkingsExist_thenDelete() {
        final var hallmarking1 = this.hallmarkingGenerator.generate();
        final var hallmarking2 = this.hallmarkingGenerator.generate();
        final var hallmarkingOtherPosition = this.hallmarkingGenerator.generate();
        final PositionContext positionContext = this.storageHelper.store(this.positionContextGenerator.generate(pc -> pc
                .orderId(ORDER_ID)
                .orderBusinessId(ORDER_BUSINESS_ID)
                .positionId(UUID.randomUUID())
                .hallmarkings(List.of(hallmarking1, hallmarking2))
        ));
        this.storageHelper.store(this.positionContextGenerator.generate(pc -> pc
                .orderId(ORDER_ID)
                .orderBusinessId(ORDER_BUSINESS_ID)
                .positionId(UUID.randomUUID())
                .hallmarkings(List.of(hallmarkingOtherPosition))
        ));

        adapterUnderTest.deleteAllByPositionId(positionContext.getPositionId());

        final var foundHallmarkings = this.hallmarkingRepository.findAll();
        assertThat(foundHallmarkings)
                .hasSize(1)
                .map(Hallmarking::getId)
                .contains(hallmarkingOtherPosition.getId())
                .doesNotContain(hallmarking1.getId(), hallmarking2.getId());
    }

    @Test
    void findById_whenHallmarkingWithGivenIdExists_thenReturn() {
        final var hallmarking = this.hallmarkingGenerator.generate();
        this.storageHelper.store(this.positionContextGenerator.generate(pc -> pc
                                                                                .orderId(ORDER_ID)
                                                                                .orderBusinessId(ORDER_BUSINESS_ID)
                                                                                .positionId(UUID.randomUUID())
                                                                                .hallmarkings(List.of(hallmarking))
                                                                       ));

        assertThat(this.adapterUnderTest.findById(hallmarking.getId()))
                .isPresent()
                .satisfies(receivedHallmarking -> assertThat(receivedHallmarking.get().getId()).isEqualTo(hallmarking.getId()));
    }

    @Test
    void findById_whenHallmarkingDontExist_thenReturnEmptyOptional() {
        assertThat(this.adapterUnderTest.findById(UUID.randomUUID()))
                .isInstanceOf(Optional.class)
                .isEmpty();
    }

    @Test
    void deleteById_whenHallmarkingExistWithGivenId_thenDeleteHallmarking() {
        final var hallmarking = this.hallmarkingGenerator.generate();
        this.storageHelper.store(this.positionContextGenerator.generate(pc -> pc
                                                                                .orderId(ORDER_ID)
                                                                                .orderBusinessId(ORDER_BUSINESS_ID)
                                                                                .positionId(UUID.randomUUID())
                                                                                .hallmarkings(List.of(hallmarking))
                                                                       ));

        this.adapterUnderTest.deleteById(hallmarking.getId());

        assertThat(this.adapterUnderTest.findById(hallmarking.getId()))
                .isInstanceOf(Optional.class)
                .isEmpty();
    }

    @Test
    void findByOrderIdPerPosition_whenTwoPositionContextWithHallmarking_thenReturnMapWithTwoKeys() {
        final var hallmarking1 = this.hallmarkingGenerator.generate();
        final PositionContext positionContext = this.storageHelper.store(this.positionContextGenerator.generate(pc -> pc
                                                                                                                        .orderId(ORDER_ID)
                                                                                                                        .orderBusinessId(ORDER_BUSINESS_ID)
                                                                                                                        .positionId(UUID.randomUUID())
                                                                                                                        .hallmarkings(List.of(hallmarking1))
                                                                                                               ));

        final var hallmarking2 = this.hallmarkingGenerator.generate();
        final PositionContext positionContext2 = this.storageHelper.store(this.positionContextGenerator.generate(pc -> pc
                                                                                                                         .orderId(ORDER_ID)
                                                                                                                         .orderBusinessId(ORDER_BUSINESS_ID)
                                                                                                                         .positionId(UUID.randomUUID())
                                                                                                                         .hallmarkings(List.of(hallmarking2))
                                                                                                                ));

        final Map<UUID, List<Hallmarking>> foundHallmarkingPerPosition = adapterUnderTest.findByOrderIdPerPosition(ORDER_ID);

        assertThat(foundHallmarkingPerPosition.keySet()).hasSize(2);
        assertThat(foundHallmarkingPerPosition.get(positionContext.getPositionId()).getFirst()).usingRecursiveComparison()
                                                                                               .ignoringFields("auditMetadata")
                                                                                               .isEqualTo(hallmarking1);
        assertThat(foundHallmarkingPerPosition.get(positionContext2.getPositionId()).getFirst()).usingRecursiveComparison()
                                                                                                .ignoringFields("auditMetadata")
                                                                                                .isEqualTo(hallmarking2);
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
                .orderId(ORDER_ID)
                .orderBusinessId(ORDER_BUSINESS_ID)
                .hallmarkings(List.of(hallmarking1, hallmarking2, lastHallmarking))
        ));
        return lastHallmarking;
    }
}
