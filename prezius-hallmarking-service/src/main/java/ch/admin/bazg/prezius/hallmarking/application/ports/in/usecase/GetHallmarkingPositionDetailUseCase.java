package ch.admin.bazg.prezius.hallmarking.application.ports.in.usecase;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.hallmarking.domain.Hallmarking;
import ch.admin.bazg.prezius.hallmarking.domain.valueobject.Position;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.UUID;

@Validated
public interface GetHallmarkingPositionDetailUseCase {

    Output process(@NotNull UUID positionId, @NotNull AuthorizationInfo authorizationInfo);

    @Builder(toBuilder = true)
    record Output(Position position,
                  List<Hallmarking> hallmarkingList,
                  Hallmarking.HallmarkingType hallmarkingType,
                  Hallmarking.HallmarkingMethod hallmarkingMethod) {}
}
