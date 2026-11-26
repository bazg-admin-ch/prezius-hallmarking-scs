package ch.admin.bazg.prezius.hallmarking.adapter.out.rest.prezius.order;

import ch.admin.bazg.prezius.common.dto.HallmarkingOrderPublicRestDto;
import ch.admin.bazg.prezius.common.dto.HallmarkingPositionPublicRestDto;
import ch.admin.bazg.prezius.common.orderPublicApiClient.PreziusOrderPublicApiClient;
import ch.admin.bazg.prezius.hallmarking.application.ports.out.GetOrdersPort;
import ch.admin.bazg.prezius.hallmarking.application.ports.out.GetPositionsPort;
import ch.admin.bazg.prezius.hallmarking.domain.valueobject.Order;
import ch.admin.bazg.prezius.hallmarking.domain.valueobject.Position;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
class OrdersServicePublicRestApiAdapter implements GetOrdersPort, GetPositionsPort {

    private final PreziusOrderPublicApiClient preziusOrderPublicApiClient;
    private final HallmarkingOrderPublicRestDtoMapper hallmarkingOrderPublicRestDtoMapper;
    private final HallmarkingPositionPublicRestDtoMapper hallmarkingPositionPublicRestDtoMapper;

    public Order getOrderById(final UUID orderId) {
        final HallmarkingOrderPublicRestDto responseDto = this.preziusOrderPublicApiClient.fetchHallmarkingOrderById(orderId);
        return hallmarkingOrderPublicRestDtoMapper.toModel(responseDto);
    }

    public Position getPositionById(final UUID positionId) {
        final HallmarkingPositionPublicRestDto responseDto = preziusOrderPublicApiClient.fetchHallmarkingPositionById(positionId);

        return hallmarkingPositionPublicRestDtoMapper.toModel(responseDto);
    }
}
