package ch.admin.bazg.prezius.hallmarking.application.ports.in.query;

import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;

import java.util.UUID;

@Validated
public interface GetOrderReferenceQuery {

    OrderReference getOrderReference(@NotNull String orderIdOrOrderBusinessId);

    record OrderReference(UUID orderId, String orderBusinessId) {}
}
