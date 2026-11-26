package ch.admin.bazg.prezius.hallmarking.application.ports.in.usecase;

import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;

import java.util.UUID;

@Validated
public interface CreatePositionContextUseCase {

    void process(@NotNull @Valid Input input);

    record Input(
            @NotNull UUID positionId,
            @NotNull UUID orderId,
            @NotNull String orderBusinessId,
            @NotNull ControlOffice controlOffice,
            @NotNull String orderType
            ) {}
}
