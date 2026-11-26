package ch.admin.bazg.prezius.hallmarking.application.ports.in.query;

import ch.admin.bazg.prezius.hallmarking.domain.Hallmarking;

import java.util.Optional;

public interface GetLastModifiedHallmarkingQuery {
    Optional<Hallmarking> get(String orderBusinessId);
}
