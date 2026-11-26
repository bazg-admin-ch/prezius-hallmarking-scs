package ch.admin.bazg.prezius.hallmarking.adapter.out.rest.prezius.order;

import ch.admin.bazg.prezius.common.dto.HallmarkingPositionPublicRestDto;
import ch.admin.bazg.prezius.hallmarking.domain.valueobject.Position;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;


@Mapper(componentModel = "spring")
interface HallmarkingPositionPublicRestDtoMapper {

    @Mapping(target = "gold", source = "au")
    @Mapping(target = "silver", source = "ag")
    @Mapping(target = "platinum", source = "pt")
    @Mapping(target = "palladium", source = "pd")
    Position toModel(HallmarkingPositionPublicRestDto hallmarkingPositionPublicRestDto);
}
