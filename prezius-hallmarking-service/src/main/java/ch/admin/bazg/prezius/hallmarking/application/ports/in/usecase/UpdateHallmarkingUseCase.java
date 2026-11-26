package ch.admin.bazg.prezius.hallmarking.application.ports.in.usecase;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.hallmarking.domain.Hallmarking;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.validation.annotation.Validated;

import java.util.UUID;

@Validated
public interface UpdateHallmarkingUseCase {

    Hallmarking process(@NotNull @Valid UpdateHallmarkingUseCase.Input input);

    record Input(
            @NotNull UUID hallmarkingId,
            @NotNull Hallmarking.HallmarkingType hallmarkingType,
            @NotNull Hallmarking.HallmarkingMethod hallmarkingMethod,
            @Size(max = 20, message = "The value must be less than or equal to 20")
            String hallmarkingToolReference,
            @NotNull AuthorizationInfo authorizationInfo
    ) {}
}
