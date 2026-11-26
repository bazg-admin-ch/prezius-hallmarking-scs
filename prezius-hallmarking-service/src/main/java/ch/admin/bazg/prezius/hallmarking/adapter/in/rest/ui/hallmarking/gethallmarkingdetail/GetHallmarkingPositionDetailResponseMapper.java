package ch.admin.bazg.prezius.hallmarking.adapter.in.rest.ui.hallmarking.gethallmarkingdetail;

import ch.admin.bazg.prezius.hallmarking.application.ports.in.usecase.GetHallmarkingPositionDetailUseCase.Output;
import ch.admin.bazg.prezius.hallmarking.domain.Hallmarking;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
interface GetHallmarkingPositionDetailResponseMapper {

    @Mapping(source = "outputResult.position", target = ".")
    @Mapping(source = "outputResult.position.number", target = "positionNumber")
    @Mapping(source = "outputResult.position.silver", target = "hasSilver")
    @Mapping(source = "outputResult.position.gold", target = "hasGold")
    @Mapping(source = "outputResult.position.platinum", target = "hasPlatinum")
    @Mapping(source = "outputResult.position.palladium", target = "hasPalladium")
    @Mapping(source = "outputResult.hallmarkingList", target = "hallmarkings")
    HallmarkingPositionDetailResponseDto toResponseDto(Output outputResult);

    HallmarkingPositionDetailResponseDto.HallmarkingListItemDto toHallmarkingListItemDto(Hallmarking hallmarking);

    List<HallmarkingPositionDetailResponseDto.HallmarkingListItemDto> toListOfHallmarkingListItemDto(List<Hallmarking> hallmarkings);
}
