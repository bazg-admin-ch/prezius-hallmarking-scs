package ch.admin.bazg.prezius.hallmarking.application.implementation.gethallmarking;

import ch.admin.bazg.prezius.hallmarking.application.ports.in.query.GetHallmarkingsByOrderBusinessIdQuery;
import ch.admin.bazg.prezius.hallmarking.application.ports.out.persistence.GetHallmarkingsPort;
import ch.admin.bazg.prezius.hallmarking.domain.Hallmarking;
import ch.admin.bit.jeap.db.tx.TransactionalReadReplica;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
@Component
@RequiredArgsConstructor
@TransactionalReadReplica
class GetHallmarkingByOrderBusinessIdHandler implements GetHallmarkingsByOrderBusinessIdQuery {

    private final GetHallmarkingsPort getHallmarkingsPort;

    @Override
    public List<Hallmarking> process(final String orderBusinessId) {
        return this.getHallmarkingsPort.findByOrderBusinessId(orderBusinessId);
    }
}
