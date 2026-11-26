package ch.admin.bazg.prezius.hallmarking.adapter.in.rest.publicapi.hallmarking.audit;


import ch.admin.bazg.prezius.hallmarking.domain.Hallmarking;
import ch.admin.bazg.prezius.common.audit.AuditPublicDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
interface HallmarkingAuditPublicRestDtoMapper {
    @Mapping(target = "fullName", source = "auditMetadata.modifiedBy.fullName")
    @Mapping(target = "preferredUsername", source = "auditMetadata.modifiedBy.preferredUsername")
    @Mapping(target = "system", source = "auditMetadata.modifiedBy.system")
    @Mapping(target = "modifiedDate", source = "auditMetadata.modifiedDate")
    AuditPublicDto toRestDto(Hallmarking hallmarking);
}
