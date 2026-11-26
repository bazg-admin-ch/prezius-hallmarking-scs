package ch.admin.bazg.prezius.hallmarking.application.ports.in.usecase;


import java.util.UUID;

public interface MarkHallmarkingDoneIfPieceCountZeroUseCase {

    void process(UUID positionId);
}
