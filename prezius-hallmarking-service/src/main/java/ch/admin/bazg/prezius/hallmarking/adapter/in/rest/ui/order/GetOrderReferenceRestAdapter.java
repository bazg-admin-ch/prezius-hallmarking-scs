package ch.admin.bazg.prezius.hallmarking.adapter.in.rest.ui.order;

import ch.admin.bazg.prezius.hallmarking.application.ports.in.query.GetOrderReferenceQuery;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@Tag(name = "Get orderReference by orderBusinessId or orderId (UUID)")
@RestController
@RequestMapping("/api/ui/orders")
@RequiredArgsConstructor
class GetOrderReferenceRestAdapter {

    private final GetOrderReferenceQuery getOrderReferenceQuery;

    @Operation(summary = "Get orderReference by orderBusinessId or orderId (UUID)")
    @PreAuthorize("hasRole('order', 'read')")
    @GetMapping("/{orderIdOrOrderBusinessId}/orderReference")
    public GetOrderReferenceResponseDto getOrderReference(
            @PathVariable final String orderIdOrOrderBusinessId) {
        final GetOrderReferenceQuery.OrderReference orderReference = getOrderReferenceQuery.getOrderReference(orderIdOrOrderBusinessId);
        return new GetOrderReferenceResponseDto(orderReference.orderId(), orderReference.orderBusinessId());
    }

    record GetOrderReferenceResponseDto(UUID orderId, String orderBusinessId) {}
}
