package ch.admin.bazg.prezius.hallmarking.application.ports.in.usecase;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;

import java.util.UUID;

@Validated
public interface DeleteHallmarkingUseCase {

    void process(@NotNull UUID hallmarkingId, @NotNull AuthorizationInfo authorizationInfo);
}
