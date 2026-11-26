package ch.admin.bazg.prezius.hallmarking.adapter.in.rest.ui.hallmarking.create;

import ch.admin.bazg.prezius.hallmarking.domain.Hallmarking;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
interface CreateHallmarkingResponseMapper {

    @Mapping(source = "positionContext.positionId", target = "positionId")
    CreateHallmarkingResponseDto toResponseDto(Hallmarking hallmarking);
}
