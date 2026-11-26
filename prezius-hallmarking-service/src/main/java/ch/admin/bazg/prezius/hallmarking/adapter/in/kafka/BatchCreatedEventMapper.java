package ch.admin.bazg.prezius.hallmarking.adapter.in.kafka;

import ch.admin.bazg.prezius.PreziusBatchCreatedEvent;
import ch.admin.bazg.prezius.hallmarking.application.ports.in.usecase.CreatePositionContextUseCase;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
interface BatchCreatedEventMapper {

    @Mapping(source = "references.orderRef.orderId", target = "orderId")
    @Mapping(source = "references.orderRef.type", target = "orderType")
    @Mapping(source = "references.orderRef.orderBusinessId", target = "orderBusinessId")
    @Mapping(source = "references.batchReference.batchId", target = "positionId")
    @Mapping(source = "references.controlOfficeReference.controlOffice", target = "controlOffice")
    CreatePositionContextUseCase.Input toInput(PreziusBatchCreatedEvent event);
}
