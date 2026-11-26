package ch.admin.bazg.prezius.hallmarking.application.ports.out.persistence;

import java.util.UUID;

public interface DeletePositionContextPort {

    void delete(UUID positionId);
}
