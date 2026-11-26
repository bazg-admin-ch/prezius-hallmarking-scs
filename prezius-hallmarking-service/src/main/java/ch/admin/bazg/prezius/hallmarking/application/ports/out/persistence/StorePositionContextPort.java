package ch.admin.bazg.prezius.hallmarking.application.ports.out.persistence;

import ch.admin.bazg.prezius.hallmarking.domain.PositionContext;

public interface StorePositionContextPort {

    PositionContext store(PositionContext positionContext);
}
