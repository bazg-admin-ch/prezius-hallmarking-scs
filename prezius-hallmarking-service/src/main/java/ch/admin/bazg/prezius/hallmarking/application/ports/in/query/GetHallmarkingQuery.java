package ch.admin.bazg.prezius.hallmarking.application.ports.in.query;

import ch.admin.bazg.prezius.hallmarking.domain.Hallmarking;

import java.util.UUID;

public interface GetHallmarkingQuery {
    Hallmarking getByHallmarkingId(UUID hallmarkingId);
}
