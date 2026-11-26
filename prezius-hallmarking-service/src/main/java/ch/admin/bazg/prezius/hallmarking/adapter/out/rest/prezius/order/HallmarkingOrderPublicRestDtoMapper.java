package ch.admin.bazg.prezius.hallmarking.adapter.out.rest.prezius.order;

import ch.admin.bazg.prezius.common.dto.HallmarkingOrderPublicRestDto;
import ch.admin.bazg.prezius.hallmarking.domain.valueobject.BusinessPartner;
import ch.admin.bazg.prezius.hallmarking.domain.valueobject.Order;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {HallmarkingPositionPublicRestDtoMapper.class})
interface HallmarkingOrderPublicRestDtoMapper {

    @Mapping(target = "orderId", source = "id")
    @Mapping(target = "id", source = "orderBusinessId")
    @Mapping(target = "businessPartner", source = "businessPartnerId")
    @Mapping(target = "intermediaryBusinessPartner", source = "intermediaryBusinessPartnerId")
    @Mapping(target = "creationDate", ignore = true)
    Order toModel(HallmarkingOrderPublicRestDto hallmarkingOrderPublicRestDto);

    default BusinessPartner toBusinessPartner(final String businessPartnerId) {
        return new BusinessPartner(businessPartnerId, null);
    }
}
