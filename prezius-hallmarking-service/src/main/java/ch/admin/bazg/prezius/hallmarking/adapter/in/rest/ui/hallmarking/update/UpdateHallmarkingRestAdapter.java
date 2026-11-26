package ch.admin.bazg.prezius.hallmarking.adapter.in.rest.ui.hallmarking.update;

import ch.admin.bazg.prezius.common.authorization.PreziusAuthorizationService;
import ch.admin.bazg.prezius.hallmarking.application.ports.in.usecase.UpdateHallmarkingUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@Tag(name = "Update a hallmarking")
@RestController
@RequestMapping("/api/ui/hallmarkings")
@RequiredArgsConstructor
class UpdateHallmarkingRestAdapter {

    private final UpdateHallmarkingUseCase updateHallmarkingUseCase;
    private final UpdateHallmarkingRequestMapper requestMapper;
    private final PreziusAuthorizationService authorizationService;

    @Operation(
            summary = "Update a hallmarking",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "HallmarkingResponseDto",
                    content = @Content(
                            examples = @ExampleObject(
                                    description = "Example HallmarkingRequestDto",
                                    value = UPDATE_HALLMARKING_EXAMPLE_REQUEST_DTO)))
    )
    @PutMapping(
            value = "/{hallmarkingId}",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    @PreAuthorize("hasRoleForAllPartners('hallmarking', 'update')")
    public ResponseEntity<Void> updateHallmarking(@PathVariable final UUID hallmarkingId, @RequestBody @Valid final UpdateHallmarkingRequestDto updateRequestDto) {
        final var input = requestMapper.toInput(hallmarkingId, updateRequestDto, authorizationService.generateAuthorizationInfo("hallmarking", "update"));
        updateHallmarkingUseCase.process(input);
        return ResponseEntity.noContent().build();
    }

    public static final String UPDATE_HALLMARKING_EXAMPLE_REQUEST_DTO = """
            {
                    "hallmarkingType": "SINGLE_SWISS",
                    "hallmarkingMethod": "MECHANICAL",
                    "hallmarkingToolReference": "ref"
            }
            """;
}
