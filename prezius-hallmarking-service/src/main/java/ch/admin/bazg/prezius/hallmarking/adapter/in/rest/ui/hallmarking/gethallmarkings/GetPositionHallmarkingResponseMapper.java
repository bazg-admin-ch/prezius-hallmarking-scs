package ch.admin.bazg.prezius.hallmarking.adapter.in.rest.ui.hallmarking.gethallmarkings;


import ch.admin.bazg.prezius.hallmarking.application.ports.in.usecase.GetPositionHallmarkingUseCase.Output;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
interface GetPositionHallmarkingResponseMapper {

    @Mapping(source = "outputResult.position", target = ".")
    @Mapping(source = "outputResult.position.number", target = "positionNumber")
    @Mapping(source = "outputResult.position.silver", target = "hasSilver")
    @Mapping(source = "outputResult.position.gold", target = "hasGold")
    @Mapping(source = "outputResult.position.platinum", target = "hasPlatinum")
    @Mapping(source = "outputResult.position.palladium", target = "hasPalladium")
    PositionWithHallmarkingResponseDto toResponseDto(Output outputResult);

    List<PositionWithHallmarkingResponseDto> toResponseDtoList(List<Output> outputResultList);

}
