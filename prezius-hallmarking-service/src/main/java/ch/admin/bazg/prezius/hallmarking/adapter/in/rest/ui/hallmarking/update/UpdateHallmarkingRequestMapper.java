package ch.admin.bazg.prezius.hallmarking.adapter.in.rest.ui.hallmarking.update;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.hallmarking.application.ports.in.usecase.UpdateHallmarkingUseCase;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper(componentModel = "spring")
interface UpdateHallmarkingRequestMapper {

    UpdateHallmarkingUseCase.Input toInput(UUID hallmarkingId, UpdateHallmarkingRequestDto dto, AuthorizationInfo authorizationInfo);
}
