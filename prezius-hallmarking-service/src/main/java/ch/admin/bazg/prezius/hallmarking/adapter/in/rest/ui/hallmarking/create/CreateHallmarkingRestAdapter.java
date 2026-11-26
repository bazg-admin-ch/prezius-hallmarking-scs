package ch.admin.bazg.prezius.hallmarking.adapter.in.rest.ui.hallmarking.create;

import ch.admin.bazg.prezius.common.authorization.PreziusAuthorizationService;
import ch.admin.bazg.prezius.hallmarking.application.ports.in.usecase.CreateHallmarkingUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Create Hallmarking API", description = "The API for creating a hallmarking")
@RestController
@RequestMapping("/api/ui/hallmarkings")
@RequiredArgsConstructor
class CreateHallmarkingRestAdapter {

    private final CreateHallmarkingUseCase createHallmarkingUseCase;
    private final PreziusAuthorizationService authorizationService;
    private final CreateHallmarkingRequestMapper createHallmarkingRequestMapper;
    private final CreateHallmarkingResponseMapper createHallmarkingResponseMapper;

    private static final String HALLMARKING_RESOURCE = "hallmarking";

    @Operation(
            summary = "Creates a hallmarking",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "HallmarkingCreationDto",
                    content = @Content(
                            examples = @ExampleObject(
                                    description = "Example HallmarkingCreationDto",
                                    value = CREATE_HALLMARKING_REQUEST_DTO)))
    )
    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRoleForAllPartners('hallmarking', 'create')")
    public CreateHallmarkingResponseDto createHallmarking(@RequestBody @Valid final HallmarkingCreationDto creationDto) {
        final var input = createHallmarkingRequestMapper.toInput(
                creationDto,
                authorizationService.generateAuthorizationInfo(HALLMARKING_RESOURCE, "create"));
        return createHallmarkingResponseMapper.toResponseDto(createHallmarkingUseCase.process(input));
    }

    public static final String CREATE_HALLMARKING_REQUEST_DTO = """
            {
                    "positionId": "87995375-e114-4167-b7f5-906642c60568",
                    "hallmarkingType": "SINGLE_SWISS",
                    "hallmarkingMethod": "MECHANICAL",
                    "hallmarkingToolReference": "ref"
            }
            """;
}
