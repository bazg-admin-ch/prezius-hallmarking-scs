package ch.admin.bazg.prezius.hallmarking.application.implementation.updatehallmarking;

import ch.admin.bazg.prezius.common.audit.AuditMetadata;
import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.common.domain.order.Tenant;
import ch.admin.bazg.prezius.hallmarking.application.ports.in.usecase.UpdateHallmarkingUseCase;
import ch.admin.bazg.prezius.hallmarking.domain.Hallmarking;
import ch.admin.bazg.prezius.hallmarking.testenvironment.ITBase;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@RequiredArgsConstructor(onConstructor = @__(@Autowired))
class UpdateHallmarkingHandlerIT extends ITBase {

    private final UpdateHallmarkingHandler updateHallmarkingHandler;
    private final String ORDER_BUSINESS_ID = "orderBusinessId";

    @Test
    void whenHallmarkingExistsWithGivenId_thenUpdateHallmarkingAndReturn() {
        final Hallmarking savedHallmarking = createHallmarkingWithAuditData();
        final UpdateHallmarkingUseCase.Input input = new UpdateHallmarkingUseCase.Input(savedHallmarking.getId(), Hallmarking.HallmarkingType.SINGLE_SWISS,
                                                                                        Hallmarking.HallmarkingMethod.MECHANICAL, "toolRef",
                                                                                        AuthorizationInfo.createCanAccessAll());

        final Hallmarking updatedHallmarking = updateHallmarkingHandler.process(input);
        assertThat(updatedHallmarking.getHallmarkingMethod()).isEqualTo(input.hallmarkingMethod());
        assertThat(updatedHallmarking.getHallmarkingType()).isEqualTo(input.hallmarkingType());
        assertThat(updatedHallmarking.getHallmarkingToolReference()).isEqualTo(input.hallmarkingToolReference());
    }

    @Test
    void whenHallmarkingDontExists_thenThrowEntityNotFoundException() {
        final UpdateHallmarkingUseCase.Input input = new UpdateHallmarkingUseCase.Input(UUID.randomUUID(), Hallmarking.HallmarkingType.SINGLE_SWISS,
                                                                                        Hallmarking.HallmarkingMethod.MECHANICAL, "toolRef",
                                                                                        AuthorizationInfo.createCanAccessAll());

        assertThrows(EntityNotFoundException.class, () -> updateHallmarkingHandler.process(input));
    }

    @Test
    void whenUserMayNotAccessTheHallmarking_thenThrowException() {
        final Hallmarking hallmarking = createHallmarkingWithAuditData();

        final UpdateHallmarkingUseCase.Input input = new UpdateHallmarkingUseCase.Input(hallmarking.getId(), Hallmarking.HallmarkingType.SINGLE_SWISS,
                                                                                        Hallmarking.HallmarkingMethod.MECHANICAL, "toolRef",
                                                                                        new AuthorizationInfo(false, List.of(), List.of(Tenant.NE)));

        assertThrows(AccessDeniedException.class, () -> updateHallmarkingHandler.process(input));
    }

    @Test
    void whenHallmarkingIdIsNull_thenThrowException() {
        final UpdateHallmarkingUseCase.Input input = new UpdateHallmarkingUseCase.Input(null, Hallmarking.HallmarkingType.SINGLE_SWISS,
                                                                                        Hallmarking.HallmarkingMethod.MECHANICAL, "toolRef",
                                                                                        AuthorizationInfo.createCanAccessAll());

        assertThrows(ConstraintViolationException.class, () -> updateHallmarkingHandler.process(input));
    }

    @Test
    void whenHallmarkingTypeIsNull_thenThrowException() {
        final UpdateHallmarkingUseCase.Input input = new UpdateHallmarkingUseCase.Input(UUID.randomUUID(), null,
                                                                                        Hallmarking.HallmarkingMethod.MECHANICAL, "toolRef",
                                                                                        AuthorizationInfo.createCanAccessAll());

        assertThrows(ConstraintViolationException.class, () -> updateHallmarkingHandler.process(input));
    }

    @Test
    void whenHallmarkingMethodIsNull_thenThrowException() {
        final UpdateHallmarkingUseCase.Input input = new UpdateHallmarkingUseCase.Input(UUID.randomUUID(), Hallmarking.HallmarkingType.SINGLE_SWISS,
                                                                                        null, "toolRef",
                                                                                        AuthorizationInfo.createCanAccessAll());

        assertThrows(ConstraintViolationException.class, () -> updateHallmarkingHandler.process(input));
    }

    @Test
    void whenHallmarkingToolReferenceMoreThan20_thenThrowException() {
        final UpdateHallmarkingUseCase.Input input = new UpdateHallmarkingUseCase.Input(UUID.randomUUID(), Hallmarking.HallmarkingType.SINGLE_SWISS,
                                                                                        Hallmarking.HallmarkingMethod.MECHANICAL,
                                                                                        "MoreThan20Letters_MoreThan20Letters_MoreThan20Letters",
                                                                                        AuthorizationInfo.createCanAccessAll());

        assertThrows(ConstraintViolationException.class, () -> updateHallmarkingHandler.process(input));
    }

    @Test
    void whenAuthorizationInfoIsNull_thenThrowException() {
        final UpdateHallmarkingUseCase.Input input = new UpdateHallmarkingUseCase.Input(UUID.randomUUID(), Hallmarking.HallmarkingType.SINGLE_SWISS,
                                                                                        Hallmarking.HallmarkingMethod.MECHANICAL,
                                                                                        "toolRef",
                                                                                        null);

        assertThrows(ConstraintViolationException.class, () -> updateHallmarkingHandler.process(input));
    }


    private Hallmarking createHallmarkingWithAuditData() {
        final var hallmarking = this.hallmarkingGenerator.generate(h -> h.auditMetadata(new AuditMetadata()));
        final var store = this.storageHelper.store(this.positionContextGenerator.generate(pc -> pc
                                                                                                  .orderBusinessId(ORDER_BUSINESS_ID)
                                                                                                  .controlOffice(ControlOffice.BASC)
                                                                                                  .hallmarkings(List.of(hallmarking))
                                                                                         ));
        return store.getHallmarkings().getFirst();
    }
}
