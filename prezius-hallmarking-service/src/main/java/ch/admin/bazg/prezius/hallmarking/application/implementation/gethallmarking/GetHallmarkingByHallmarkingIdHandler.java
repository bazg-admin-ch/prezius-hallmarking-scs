package ch.admin.bazg.prezius.hallmarking.application.implementation.gethallmarking;

import ch.admin.bazg.prezius.hallmarking.application.ports.in.query.GetHallmarkingQuery;
import ch.admin.bazg.prezius.hallmarking.application.ports.out.persistence.GetHallmarkingsPort;
import ch.admin.bazg.prezius.hallmarking.domain.Hallmarking;
import ch.admin.bit.jeap.db.tx.TransactionalReadReplica;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@TransactionalReadReplica
class GetHallmarkingByHallmarkingIdHandler implements GetHallmarkingQuery {

    private final GetHallmarkingsPort getHallmarkingsPort;

    @Override
    public Hallmarking getByHallmarkingId(final UUID hallmarkingId) {
        return getHallmarkingsPort.findById(hallmarkingId).orElseThrow(EntityNotFoundException::new);
    }
}
