package ch.admin.bazg.prezius.hallmarking.adapter.in.rest.ui.hallmarking.gethallmarkingdetail;

import ch.admin.bazg.prezius.common.authorization.PreziusAuthorizationService;
import ch.admin.bazg.prezius.hallmarking.application.ports.in.usecase.GetHallmarkingPositionDetailUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@Tag(name = "Get hallmarking detail with position information")
@RestController
@RequestMapping({"/api/ui/positions"})
@RequiredArgsConstructor
class GetHallmarkingDetailsRestAdapter {

    private final GetHallmarkingPositionDetailUseCase getHallmarkingPositionDetailUseCase;
    private final GetHallmarkingPositionDetailResponseMapper getHallmarkingPositionDetailResponseMapper;
    private final PreziusAuthorizationService authorizationService;

    @Operation(summary = "Get hallmarking detail with position information")
    @GetMapping(
            value = "/{positionId}",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    @PreAuthorize("hasRoleForAllPartners('order', 'read') && hasRoleForAllPartners('hallmarking', 'read')")
    public HallmarkingPositionDetailResponseDto getHallmarkingPositionDetail(@PathVariable final UUID positionId) {
        final GetHallmarkingPositionDetailUseCase.Output outputUseCase = getHallmarkingPositionDetailUseCase.process(positionId,
                                                                                                                     authorizationService.generateAuthorizationInfo("hallmarking",
                                                                                                                                                                    "read"));
        return getHallmarkingPositionDetailResponseMapper.toResponseDto(outputUseCase);
    }
}
