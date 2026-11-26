package ch.admin.bazg.prezius.hallmarking.application.implementation.gethallmarking;

import ch.admin.bazg.prezius.hallmarking.application.ports.in.query.GetHallmarkingsByOrderBusinessIdQuery;
import ch.admin.bazg.prezius.hallmarking.domain.Hallmarking;
import ch.admin.bazg.prezius.hallmarking.testenvironment.ITBase;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@Transactional
class GetHallmarkingByOrderBusinessIdHandlerIT extends ITBase {

    private final GetHallmarkingsByOrderBusinessIdQuery getHallmarkingsByOrderBusinessIdQuery;

    private final String ORDER_ID = UUID.randomUUID().toString();

    @Test
    void process_whenHallmarkingsExistForGivenOrderBusinessId_thenReturnRelatedHallmarkingsList() {

        final Hallmarking expectedHallmarking1 = this.hallmarkingGenerator.generate();
        final Hallmarking expectedHallmarking2 = this.hallmarkingGenerator.generate();
        final Hallmarking unxpectedHallmarking = this.hallmarkingGenerator.generate();
        storageHelper.store(positionContextGenerator.generate(pc -> pc
                .orderBusinessId(ORDER_ID)
                .hallmarkings(List.of(expectedHallmarking1, expectedHallmarking2))
        ));
        storageHelper.store(positionContextGenerator.generate(pc -> pc
                .orderBusinessId("wrongOrderBusinessId")
                .hallmarkings(List.of(unxpectedHallmarking))
        ));

        final List<Hallmarking> expectedHallmarkings = getHallmarkingsByOrderBusinessIdQuery.process(ORDER_ID);

        assertThat(expectedHallmarkings)
                .hasSize(2)
                .map(Hallmarking::getId)
                .contains(expectedHallmarking1.getId(), expectedHallmarking2.getId())
                .doesNotContain(unxpectedHallmarking.getId());
    }

    @Test
    void process_whenHallmarkingsDontExistForGivenOrderBusinessId_thenReturnEmptyList() {
        storageHelper.store(positionContextGenerator.generate(pc -> pc
                .orderBusinessId("wrongOrderBusinessId")
                .hallmarkings(List.of(hallmarkingGenerator.generate(), hallmarkingGenerator.generate()))
        ));

        final List<Hallmarking> expectedHallmarkings = getHallmarkingsByOrderBusinessIdQuery.process(ORDER_ID);

        assertThat(expectedHallmarkings)
                .isEmpty();
    }
}
