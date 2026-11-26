package ch.admin.bazg.prezius.hallmarking.adapter.out.jpa;

import ch.admin.bazg.prezius.common.audit.AuditingConfig;
import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.hallmarking.generator.PositionContextGenerator;
import ch.admin.bazg.prezius.hallmarking.generator.dto.HallmarkingGenerator;
import ch.admin.bazg.prezius.hallmarking.testenvironment.ITPersistenceBase;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;

import java.util.ArrayList;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@Import(AuditingConfig.class)
class PositionContextJpaAdapterIT extends ITPersistenceBase {

    private final PositionContextJpaAdapter adapterUnderTest;
    private final PositionContextRepository positionContextRepository;
    private final HallmarkingRepository hallmarkingRepository;
    private final PositionContextGenerator positionContextGenerator = new PositionContextGenerator();
    private final HallmarkingGenerator hallmarkingGenerator = new HallmarkingGenerator();

    @Test
    void storeNew_whenIdDoesNotExist_thenCreatePositionContext() {
        final var positionContext = positionContextGenerator.generate();

        final var result = adapterUnderTest.store(positionContext);

        final var foundObject = positionContextRepository.findById(positionContext.getPositionId());
        assertThat(foundObject).isPresent();
        assertThat(foundObject.get()).usingRecursiveComparison().isEqualTo(positionContext);
        assertThat(result).usingRecursiveComparison().isEqualTo(positionContext);
    }

    @Test
    void store_whenIdDoesExistAndContainsHallmarkings_thenAddHallmarkingToExistingPositionContext() {
        final var positionId = UUID.randomUUID();
        final var storedPositionContext = this.storageHelper.store(positionContextGenerator.generate(pc -> pc
                .positionId(positionId)
                .hallmarkings(new ArrayList<>())
        ));
        final var newHallmarking = hallmarkingGenerator.generate(h -> h.positionContext(storedPositionContext));
        storedPositionContext.getHallmarkings().add(newHallmarking);

        adapterUnderTest.store(storedPositionContext);

        final var foundPositionContext = positionContextRepository.findById(positionId);
        assertThat(foundPositionContext).isPresent();
        assertThat(foundPositionContext.get()).usingRecursiveComparison().isEqualTo(storedPositionContext);
        assertThat(foundPositionContext.get().getHallmarkings()).hasSize(1);
        assertThat(hallmarkingRepository.count()).isEqualTo(1);
        final var foundHallmarking = hallmarkingRepository.findById(newHallmarking.getId()).orElseThrow();
        assertThat(foundHallmarking.getPositionContext().getPositionId()).isEqualTo(foundPositionContext.get().getPositionId());
    }

    @Test
    void delete_whenPositionContextExist_thenDelete() {
        final var storedPositionContext = storageHelper.store(positionContextGenerator.generate());

        adapterUnderTest.delete(storedPositionContext.getPositionId());

        assertThat(positionContextRepository.findById(storedPositionContext.getPositionId())).isEmpty();
        assertThat(positionContextRepository.findAll()).isEmpty();
    }

    @Test
    void delete_whenPositionContextDoesNotExist_thenDoNothing() {
        adapterUnderTest.delete(UUID.randomUUID());

        assertThat(positionContextRepository.count()).isZero();
    }

    @Test
    void findByPositionId_whenExists_thenReturnPositionContext() {
        final var storedPositionContext = storageHelper.store(positionContextGenerator.generate());

        final var found = adapterUnderTest.findByPositionId(storedPositionContext.getPositionId());

        assertThat(found).isPresent();
        assertThat(found.get()).usingRecursiveComparison().isEqualTo(storedPositionContext);
    }

    @Test
    void findByPositionId_whenDoesNotExist_thenReturnEmpty() {
        final var found = adapterUnderTest.findByPositionId(UUID.randomUUID());

        assertThat(found).isEmpty();
    }

    @Test
    void findControlOfficeByOrderBusinessId_whenMultiplePositionContextExistWithSameOffice_thenReturn() {
        final var expectedControlOffice = ControlOffice.CFEC;
        final var orderBusinessId = "ORDER_1";
        storageHelper.store(positionContextGenerator.generate(p -> p
                .positionId(UUID.randomUUID())
                .orderBusinessId("OTHER")
                .controlOffice(ControlOffice.GDPC)
        ));
        storageHelper.store(positionContextGenerator.generate(p -> p
                .positionId(UUID.randomUUID())
                .orderBusinessId(orderBusinessId)
                .controlOffice(expectedControlOffice)));
        storageHelper.store(positionContextGenerator.generate(p -> p
                .positionId(UUID.randomUUID())
                .orderBusinessId(orderBusinessId)
                .controlOffice(expectedControlOffice)));

        final var result = adapterUnderTest.findControlOfficeByOrderBusinessId(orderBusinessId);

        assertThat(result)
                .isPresent()
                .contains(expectedControlOffice);
    }

    @Test
    void findOrderIdByOrderBusinessId_whenMultiplePositionContextExistWithSameOrderBusinessId_thenReturn() {
        final var orderBusinessId = "orderBusinessId";
        final var orderId = UUID.randomUUID();
        storageHelper.store(positionContextGenerator.generate(p -> p
                                                                      .positionId(UUID.randomUUID())
                                                                      .orderBusinessId("OTHER")
                                                                      .controlOffice(ControlOffice.GDPC)
                                                             ));
        storageHelper.store(positionContextGenerator.generate(p -> p
                .positionId(UUID.randomUUID())
                .orderId(orderId)
                .orderBusinessId(orderBusinessId)));
        storageHelper.store(positionContextGenerator.generate(p -> p
                .positionId(UUID.randomUUID())
                .orderId(orderId)
                .orderBusinessId(orderBusinessId)));

        final var result = adapterUnderTest.findOrderIdByOrderBusinessId(orderBusinessId);

        assertThat(result)
                .isPresent()
                .contains(orderId);
    }

    @Test
    void findOrderBusinessIdByOrderId_whenMultiplePositionContextExistWithSameOrderId_thenReturn() {
        final var orderBusinessId = "orderBusinessId";
        final var orderId = UUID.randomUUID();
        storageHelper.store(positionContextGenerator.generate(p -> p
                                                                      .positionId(UUID.randomUUID())
                                                                      .orderBusinessId("OTHER")
                                                                      .controlOffice(ControlOffice.GDPC)
                                                             ));
        storageHelper.store(positionContextGenerator.generate(p -> p
                .positionId(UUID.randomUUID())
                .orderId(orderId)
                .orderBusinessId(orderBusinessId)));
        storageHelper.store(positionContextGenerator.generate(p -> p
                .positionId(UUID.randomUUID())
                .orderId(orderId)
                .orderBusinessId(orderBusinessId)));

        final var result = adapterUnderTest.findOrderBusinessIdByOrderId(orderId);

        assertThat(result)
                .isPresent()
                .contains(orderBusinessId);
    }

}
