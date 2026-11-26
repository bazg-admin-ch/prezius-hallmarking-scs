package ch.admin.bazg.prezius.hallmarking.application.ports.in.usecase;

import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;

import java.util.UUID;

@Validated
public interface DeleteHallmarkingsAndPositionContextUseCase {

    void process(@NotNull UUID positionId, String orderType);
}
