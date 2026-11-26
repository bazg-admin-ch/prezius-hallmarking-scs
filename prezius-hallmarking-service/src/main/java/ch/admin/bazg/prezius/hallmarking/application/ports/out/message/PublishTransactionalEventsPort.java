package ch.admin.bazg.prezius.hallmarking.application.ports.out.message;

import java.util.UUID;

public interface PublishTransactionalEventsPort {

    void sendPositionHallmarkingDoneEvent(UUID positionId);
}
