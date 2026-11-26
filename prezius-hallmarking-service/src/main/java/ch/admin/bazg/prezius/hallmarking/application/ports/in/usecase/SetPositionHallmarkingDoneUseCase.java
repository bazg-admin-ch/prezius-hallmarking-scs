package ch.admin.bazg.prezius.hallmarking.application.ports.in.usecase;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;

import java.util.UUID;

@Validated
public interface SetPositionHallmarkingDoneUseCase {

    void process(@NotNull UUID positionId, @NotNull AuthorizationInfo authorizationInfo);
}
