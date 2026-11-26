package ch.admin.bazg.prezius.hallmarking.application.ports.out;

import ch.admin.bazg.prezius.hallmarking.domain.valueobject.Order;

import java.util.UUID;

public interface GetOrdersPort {

    Order getOrderById(UUID orderId);
}
