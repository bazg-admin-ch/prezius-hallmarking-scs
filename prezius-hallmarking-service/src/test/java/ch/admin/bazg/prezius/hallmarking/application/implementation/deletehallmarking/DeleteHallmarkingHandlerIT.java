package ch.admin.bazg.prezius.hallmarking.application.implementation.deletehallmarking;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.common.domain.order.Tenant;
import ch.admin.bazg.prezius.hallmarking.domain.Hallmarking;
import ch.admin.bazg.prezius.hallmarking.testenvironment.ITBase;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@RequiredArgsConstructor(onConstructor = @__(@Autowired))
class DeleteHallmarkingHandlerIT extends ITBase {

    private final DeleteHallmarkingHandler handlerUnderTest;

    @Test
    void whenHallmarkingWithGivenIdExists_thenDeleteHallmarking() {
        final Hallmarking hallmarking = this.hallmarkingGenerator.generate();
        this.storageHelper.store(this.positionContextGenerator.generate(pc -> pc
                                                                                .positionId(UUID.randomUUID())
                                                                                .hallmarkings(List.of(hallmarking))
                                                                       ));

        handlerUnderTest.process(hallmarking.getId(), AuthorizationInfo.createCanAccessAll());

        assertThat(this.hallmarkingRepository.findById(hallmarking.getId()))
                .isInstanceOf(Optional.class)
                .isEmpty();
    }

    @Test
    void whenHallmarkingWithGivenIdDontExists_thenThrowException() {
        assertThrows(EntityNotFoundException.class, () -> handlerUnderTest.process(UUID.randomUUID(), AuthorizationInfo.createCanAccessAll()));
    }

    @Test
    void whenUseHasNoAccessToBAZG_thenThrowException() {
        final Hallmarking hallmarking = this.hallmarkingGenerator.generate();
        this.storageHelper.store(this.positionContextGenerator.generate(pc -> pc
                                                                                .positionId(UUID.randomUUID())
                                                                                .controlOffice(ControlOffice.BASC)
                                                                                .hallmarkings(List.of(hallmarking))
                                                                       ));

        assertThrows(AccessDeniedException.class, () -> handlerUnderTest.process(hallmarking.getId(), new AuthorizationInfo(false, List.of(), List.of(Tenant.NE))));
    }

    @Test
    void whenHallmarkingIdIsNull_thenThrowException() {
        final Hallmarking hallmarking = this.hallmarkingGenerator.generate();
        this.storageHelper.store(this.positionContextGenerator.generate(pc -> pc
                                                                                .positionId(UUID.randomUUID())
                                                                                .controlOffice(ControlOffice.BASC)
                                                                                .hallmarkings(List.of(hallmarking))
                                                                       ));

        assertThrows(ConstraintViolationException.class, () -> handlerUnderTest.process(null, new AuthorizationInfo(false, List.of(), List.of(Tenant.NE))));
    }

    @Test
    void whenAuthorizationInfoIsNull_thenThrowException() {
        final Hallmarking hallmarking = this.hallmarkingGenerator.generate();
        this.storageHelper.store(this.positionContextGenerator.generate(pc -> pc
                                                                                .positionId(UUID.randomUUID())
                                                                                .controlOffice(ControlOffice.BASC)
                                                                                .hallmarkings(List.of(hallmarking))
                                                                       ));

        assertThrows(ConstraintViolationException.class, () -> handlerUnderTest.process(hallmarking.getId(), null));
    }
}
