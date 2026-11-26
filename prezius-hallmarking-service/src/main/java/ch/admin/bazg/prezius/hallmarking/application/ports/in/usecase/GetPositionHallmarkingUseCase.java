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
public interface GetPositionHallmarkingUseCase {

    List<Output> process(@NotNull UUID orderId, @NotNull AuthorizationInfo authorizationInfo);

    @Builder(toBuilder = true)
    record Output(Position position,
                  Hallmarking.HallmarkingType hallmarkingType,
                  Hallmarking.HallmarkingMethod hallmarkingMethod,
                  int singleMechanicalHallmarkingCount,
                  int doubleMechanicalHallmarkingCount,
                  int singleLaserHallmarkingCount,
                  int doubleLaserHallmarkingCount,
                  boolean hallmarkable) {}
}
