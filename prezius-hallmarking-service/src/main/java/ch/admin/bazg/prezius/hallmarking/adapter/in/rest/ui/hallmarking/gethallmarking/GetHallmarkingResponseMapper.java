package ch.admin.bazg.prezius.hallmarking.adapter.in.rest.ui.hallmarking.gethallmarking;

import ch.admin.bazg.prezius.hallmarking.domain.Hallmarking;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
interface GetHallmarkingResponseMapper {

    @Mapping(source = "positionContext.positionId", target = "positionId")
    GetHallmarkingResponseDto toResponseDto(Hallmarking hallmarking);
}
