package ch.admin.bazg.prezius.hallmarking.application.ports.out;

import ch.admin.bazg.prezius.hallmarking.domain.valueobject.Position;

import java.util.UUID;

public interface GetPositionsPort {

    Position getPositionById(UUID positionId);
}
