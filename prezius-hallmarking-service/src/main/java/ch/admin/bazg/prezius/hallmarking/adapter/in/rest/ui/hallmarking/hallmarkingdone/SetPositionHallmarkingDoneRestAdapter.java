package ch.admin.bazg.prezius.hallmarking.adapter.in.rest.ui.hallmarking.hallmarkingdone;

import ch.admin.bazg.prezius.common.authorization.PreziusAuthorizationService;
import ch.admin.bazg.prezius.hallmarking.application.ports.in.usecase.SetPositionHallmarkingDoneUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@Tag(name = "Set hallmarking as done on the position")
@RestController
@RequestMapping({"/api/ui/positions"})
@RequiredArgsConstructor
class SetPositionHallmarkingDoneRestAdapter {

    private final SetPositionHallmarkingDoneUseCase  setPositionHallmarkingDone;
    private final PreziusAuthorizationService authorizationService;

    @Operation(summary = "Set hallmarking as done on the position")
    @PutMapping(
            value = "/{positionId}/done"
    )
    @PreAuthorize("hasRoleForAllPartners('order', 'read') && hasRoleForAllPartners('hallmarking', 'update')")
    public void setPositionHallmarkingDone(@PathVariable final UUID positionId) {
        setPositionHallmarkingDone.process(positionId, authorizationService.generateAuthorizationInfo("hallmarking", "update"));
    }
}
