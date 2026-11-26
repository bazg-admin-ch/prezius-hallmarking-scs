package ch.admin.bazg.prezius.hallmarking.application.ports.out.persistence;

import java.util.UUID;

public interface DeleteHallmarkingsPort {

    void deleteAllByPositionId(UUID positionId);
    void deleteById(UUID hallmarkingId);
}
