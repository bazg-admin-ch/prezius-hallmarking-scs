package ch.admin.bazg.prezius.hallmarking.adapter.in.rest.ui.hallmarking.gethallmarkings;

import ch.admin.bazg.prezius.common.authorization.PreziusAuthorizationService;
import ch.admin.bazg.prezius.hallmarking.application.ports.in.usecase.GetPositionHallmarkingUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@Tag(name = "Get all hallmarking positions for an order")
@RestController
@RequestMapping({"/api/ui/positions"})
@RequiredArgsConstructor
class GetPositionHallmarkingRestAdapter {

    private final GetPositionHallmarkingUseCase getPositionHallmarkingUseCase;
    private final GetPositionHallmarkingResponseMapper responseMapper;
    private final PreziusAuthorizationService authorizationService;

    @Operation(summary = "Get all hallmarking positions for an order")
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRoleForAllPartners('order', 'read') && hasRoleForAllPartners('hallmarking', 'read')")
    public List<PositionWithHallmarkingResponseDto> getPositionHallmarkingByOrderId(@RequestParam final UUID orderId) {
        final List<GetPositionHallmarkingUseCase.Output> outputList = getPositionHallmarkingUseCase.process(orderId,
                                                                                                            authorizationService.generateAuthorizationInfo("hallmarking", "read"));
        return responseMapper.toResponseDtoList(outputList);
    }
}
