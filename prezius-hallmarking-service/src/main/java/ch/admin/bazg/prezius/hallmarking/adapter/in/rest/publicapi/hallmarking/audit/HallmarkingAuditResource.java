package ch.admin.bazg.prezius.hallmarking.adapter.in.rest.publicapi.hallmarking.audit;

import ch.admin.bazg.prezius.common.audit.AuditPublicDto;
import ch.admin.bazg.prezius.hallmarking.application.ports.in.query.GetLastModifiedHallmarkingQuery;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Audit Public API", description = "The public API for getting audit information")
@RestController
@RequestMapping("/api/public/orders")
@RequiredArgsConstructor
class HallmarkingAuditResource {

    private final GetLastModifiedHallmarkingQuery getLastModifiedHallmarkingQuery;
    private final HallmarkingAuditPublicRestDtoMapper hallmarkingPublicRestDtoMapper;

    @Operation(
            summary = "Return the most recent audit record among hallmarking rows with the given orderBusinessId",
            responses = @ApiResponse(responseCode = "200", description = "Success")
    )
    @GetMapping(value = "/{orderBusinessId}/modifications", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRoleForAllPartners('', 'hallmarking', 'read')")
    public ResponseEntity<AuditPublicDto> getRecentAuditDataOfHallmarkings(@PathVariable @NotNull final String orderBusinessId) {
        return this.getLastModifiedHallmarkingQuery.get(orderBusinessId)
                .map(hallmarkingPublicRestDtoMapper::toRestDto)
                .map(ResponseEntity::ok)
                .orElseGet(() ->
                    ResponseEntity
                            .ok()
                            .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE).build()
                );
    }
}
