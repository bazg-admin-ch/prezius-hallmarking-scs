package ch.admin.bazg.prezius.hallmarking.adapter.in.rest.ui.hallmarking.gethallmarking;

import ch.admin.bazg.prezius.hallmarking.application.ports.in.query.GetHallmarkingQuery;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@Tag(name = "Get hallmarkings")
@RestController
@RequestMapping("/api/ui/hallmarkings")
@RequiredArgsConstructor
class GetHallmarkingRestController {

    private final GetHallmarkingQuery getHallmarkingQuery;
    private final GetHallmarkingResponseMapper mapper;

    @Operation(summary = "Get a hallmarking by hallmarkingId")
    @GetMapping(
            value = "/{hallmarkingId}",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    @PreAuthorize("hasRoleForAllPartners('hallmarking', 'read')")
    public ResponseEntity<GetHallmarkingResponseDto> getHallmarking(@PathVariable final UUID hallmarkingId) {
        final var result = getHallmarkingQuery.getByHallmarkingId(hallmarkingId);
        return ResponseEntity.ok(mapper.toResponseDto(result));
    }
}
