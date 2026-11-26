package ch.admin.bazg.prezius.hallmarking.adapter.in.rest.publicapi.hallmarking;

import ch.admin.bazg.prezius.hallmarking.application.ports.in.query.GetHallmarkingsByOrderBusinessIdQuery;
import ch.admin.bazg.prezius.hallmarking.domain.Hallmarking;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static java.util.stream.Collectors.groupingBy;

@Tag(name = "Get Hallmarkings for Order PUBLIC API", description = "The PUBLIC API for getting hallmarkings for an order")
@RestController
@RequestMapping("/api/public/orders")
@RequiredArgsConstructor
class HallmarkingResource {

    private final GetHallmarkingsByOrderBusinessIdQuery getHallmarkingsByOrderBusinessIdQuery;
    private final HallmarkingPublicRestDtoMapper hallmarkingPublicRestDtoMapper;

    @Operation(
            summary = "Return a list of hallmarkings for every position in an order",
            responses = @ApiResponse(responseCode = "200", description = "Success")
    )
    @GetMapping(value = "/{orderBusinessId}/hallmarkings", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRoleForAllPartners('', 'hallmarking', 'read')")
    public Map<UUID, List<HallmarkingPublicDto>> getHallmarkingByOrderBusinessId(@PathVariable @NotNull final String orderBusinessId) {
        final List<Hallmarking> hallmarkings = this.getHallmarkingsByOrderBusinessIdQuery.process(orderBusinessId);
        return hallmarkings.stream().map(hallmarkingPublicRestDtoMapper::toRestDto).collect(groupingBy(HallmarkingPublicDto::positionId));
    }
}
