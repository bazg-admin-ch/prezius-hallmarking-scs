package ch.admin.bazg.prezius.hallmarking.application.ports.out.persistence;

import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.hallmarking.domain.PositionContext;

import java.util.Optional;
import java.util.UUID;

public interface GetPositionContextPort {

    Optional<PositionContext> findByPositionId(final UUID positionId);

    Optional<ControlOffice> findControlOfficeByOrderBusinessId(final String orderBusinessId);

    Optional<UUID> findOrderIdByOrderBusinessId(final String orderBusinessId);

    Optional<String> findOrderBusinessIdByOrderId(final UUID orderId);
}
