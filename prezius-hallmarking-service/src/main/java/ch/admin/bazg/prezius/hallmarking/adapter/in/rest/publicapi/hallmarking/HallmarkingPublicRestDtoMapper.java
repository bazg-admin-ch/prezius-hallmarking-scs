package ch.admin.bazg.prezius.hallmarking.adapter.in.rest.publicapi.hallmarking;


import ch.admin.bazg.prezius.hallmarking.domain.Hallmarking;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
interface HallmarkingPublicRestDtoMapper {

    @Mapping(source = "positionContext.positionId", target = "positionId")
    @Mapping(source = "positionContext.orderBusinessId", target = "orderBusinessId")
    HallmarkingPublicDto toRestDto(final Hallmarking hallmarking);
}
