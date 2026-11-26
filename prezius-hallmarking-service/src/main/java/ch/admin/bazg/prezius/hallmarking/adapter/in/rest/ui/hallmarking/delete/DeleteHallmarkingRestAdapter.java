package ch.admin.bazg.prezius.hallmarking.adapter.in.rest.ui.hallmarking.delete;

import ch.admin.bazg.prezius.common.authorization.PreziusAuthorizationService;
import ch.admin.bazg.prezius.hallmarking.application.ports.in.usecase.DeleteHallmarkingUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@Tag(name = "Delete a hallmarking")
@RestController
@RequestMapping("/api/ui/hallmarkings")
@RequiredArgsConstructor
class DeleteHallmarkingRestAdapter {

    private final DeleteHallmarkingUseCase deleteHallmarkingUseCase;
    private final PreziusAuthorizationService authorizationService;

    @Operation(summary = "Delete a hallmarking")
    @DeleteMapping(
            value = "/{hallmarkingId}"
    )
    @PreAuthorize("hasRoleForAllPartners('hallmarking', 'delete')")
    public void deleteHallmarking(@PathVariable final UUID hallmarkingId) {
        deleteHallmarkingUseCase.process(hallmarkingId,
                                         authorizationService.generateAuthorizationInfo("hallmarking", "delete"));
    }
}
