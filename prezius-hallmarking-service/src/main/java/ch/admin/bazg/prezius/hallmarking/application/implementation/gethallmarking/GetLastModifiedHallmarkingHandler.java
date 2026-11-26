package ch.admin.bazg.prezius.hallmarking.application.implementation.gethallmarking;

import ch.admin.bazg.prezius.hallmarking.application.ports.in.query.GetLastModifiedHallmarkingQuery;
import ch.admin.bazg.prezius.hallmarking.application.ports.out.persistence.GetHallmarkingsPort;
import ch.admin.bazg.prezius.hallmarking.domain.Hallmarking;
import ch.admin.bit.jeap.db.tx.TransactionalReadReplica;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@TransactionalReadReplica
class GetLastModifiedHallmarkingHandler implements GetLastModifiedHallmarkingQuery {

    private final GetHallmarkingsPort getHallmarkingsPort;

    @Override
    public Optional<Hallmarking> get(final String orderBusinessId) {
        return this.getHallmarkingsPort.findLastModifiedHallmarkingByOrderBusinessId(orderBusinessId);
    }
}
