package ch.admin.bazg.prezius.hallmarking.application.implementation.setpositionhallmarkingdone;

import ch.admin.bazg.prezius.common.audit.AuditMetadata;
import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.common.domain.order.Tenant;
import ch.admin.bazg.prezius.hallmarking.application.ports.out.message.PublishTransactionalEventsPort;
import ch.admin.bazg.prezius.hallmarking.testenvironment.ITBase;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

@RequiredArgsConstructor(onConstructor = @__(@Autowired))
class SetPositionHallmarkingDoneHandlerIT extends ITBase {

    private final SetPositionHallmarkingDoneHandler handlerUnderTest;

    @MockitoBean
    private final PublishTransactionalEventsPort publishTransactionalEventsPort;

    @Test
    void whenParamsAreCorrect_thenSendPositionHallmarkingDoneEvent() {
        final var hallmarking = this.hallmarkingGenerator.generate(h -> h.auditMetadata(new AuditMetadata()));
        final var positionContext = this.storageHelper.store(this.positionContextGenerator.generate(pc -> pc.hallmarkings(List.of(hallmarking))));

        handlerUnderTest.process(positionContext.getPositionId(), AuthorizationInfo.createCanAccessAll());

        verify(publishTransactionalEventsPort).sendPositionHallmarkingDoneEvent(eq(positionContext.getPositionId()));
    }

    @Test
    void whenUseHasNoAccessToBAZG_thenThrowException() {
        final var hallmarking = this.hallmarkingGenerator.generate(h -> h.auditMetadata(new AuditMetadata()));
        final var positionContext = this.storageHelper.store(this.positionContextGenerator.generate(pc -> pc
                                                                                                            .controlOffice(ControlOffice.BASC)
                                                                                                            .hallmarkings(List.of(hallmarking))
                                                                                                   ));

        assertThrows(AccessDeniedException.class, () -> handlerUnderTest.process(positionContext.getPositionId(),
                                                                                 new AuthorizationInfo(false, List.of(), List.of(Tenant.NE))));
    }

    @Test
    void whenPositionIdIsNull_thenThrowException() {
        assertThrows(ConstraintViolationException.class, () -> handlerUnderTest.process(null, AuthorizationInfo.createCanAccessAll()));
    }

    @Test
    void whenAuthorizationInfoIsNull_thenThrowException() {
        assertThrows(ConstraintViolationException.class, () -> handlerUnderTest.process(UUID.randomUUID(), null));
    }
}
