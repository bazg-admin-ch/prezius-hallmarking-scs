package ch.admin.bazg.prezius.hallmarking.adapter.in.rest.ui.hallmarking.create;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.hallmarking.application.ports.in.usecase.CreateHallmarkingUseCase;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
interface CreateHallmarkingRequestMapper {

    CreateHallmarkingUseCase.Input toInput(HallmarkingCreationDto dto, AuthorizationInfo authorizationInfo);
}
