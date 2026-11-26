package ch.admin.bazg.prezius.hallmarking.application.implementation.gethallmarkingdetail;

import ch.admin.bazg.prezius.common.audit.AuditMetadata;
import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.common.domain.order.Tenant;
import ch.admin.bazg.prezius.hallmarking.application.ports.in.usecase.GetHallmarkingPositionDetailUseCase;
import ch.admin.bazg.prezius.hallmarking.application.ports.out.GetOrdersPort;
import ch.admin.bazg.prezius.hallmarking.application.ports.out.GetPositionsPort;
import ch.admin.bazg.prezius.hallmarking.application.ports.out.external.GetComplaintsPort;
import ch.admin.bazg.prezius.hallmarking.domain.Hallmarking;
import ch.admin.bazg.prezius.hallmarking.domain.PositionContext;
import ch.admin.bazg.prezius.hallmarking.domain.valueobject.Complaint;
import ch.admin.bazg.prezius.hallmarking.domain.valueobject.Position;
import ch.admin.bazg.prezius.hallmarking.testenvironment.ITBase;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@RequiredArgsConstructor(onConstructor = @__(@Autowired))
class GetHallmarkingDetailHandlerIT extends ITBase {

    @MockitoBean
    private GetOrdersPort getOrdersPort;

    @MockitoBean
    private GetPositionsPort getPositionsPort;

    @MockitoBean
    private GetComplaintsPort getComplaintsPort;

    private final GetHallmarkingDetailHandler handlerUnderTest;

    @Test
    void whenPositionWithHallmarkingExists_thenReturnCorrectOutput() {
        final var orderBusinessId = "orderBusinessId";
        final var orderId = UUID.randomUUID();
        final var hallmarking = this.hallmarkingGenerator.generate(h -> h
                                                                           .auditMetadata(new AuditMetadata())
                                                                           .hallmarkingMethod(Hallmarking.HallmarkingMethod.MECHANICAL)
                                                                           .hallmarkingType(Hallmarking.HallmarkingType.DOUBLE)
                                                                  );
        final PositionContext positionContext = this.storageHelper.store(this.positionContextGenerator.generate(pc -> pc
                                                                                                                        .orderId(orderId)
                                                                                                                        .orderBusinessId(orderBusinessId)
                                                                                                                        .controlOffice(ControlOffice.BASC)
                                                                                                                        .hallmarkings(List.of(hallmarking))
                                                                                                               ));
        final Position position = positionGenerator.generate(p -> p.setId(positionContext.getPositionId()));

        final Complaint complaint = complaintGenerator.generate(complaintBuilder -> complaintBuilder.positionId(position.getId()));

        when(getPositionsPort.getPositionById(position.getId())).thenReturn(position);
        when(getComplaintsPort.getAllByOrderId(orderId)).thenReturn(List.of(complaint));

        final GetHallmarkingPositionDetailUseCase.Output resultedOutput = handlerUnderTest.process(position.getId(), AuthorizationInfo.createCanAccessAll());

        assertThat(resultedOutput).isNotNull();
        assertThat(resultedOutput.position()).isEqualTo(position);
        assertThat(resultedOutput.hallmarkingList()).hasSize(1);
        assertThat(resultedOutput.hallmarkingList().getFirst().getId()).isEqualTo(positionContext.getHallmarkings().getFirst().getId());
        assertThat(resultedOutput.hallmarkingList().getFirst().getHallmarkingType()).isEqualTo(positionContext.getHallmarkings().getFirst().getHallmarkingType());
        assertThat(resultedOutput.hallmarkingList().getFirst().getHallmarkingMethod()).isEqualTo(positionContext.getHallmarkings().getFirst().getHallmarkingMethod());
        assertThat(resultedOutput.hallmarkingList().getFirst().getHallmarkingToolReference()).isEqualTo(positionContext.getHallmarkings().getFirst().getHallmarkingToolReference());
        assertThat(resultedOutput.hallmarkingMethod()).isEqualTo(Hallmarking.HallmarkingMethod.MECHANICAL);
        assertThat(resultedOutput.hallmarkingType()).isEqualTo(Hallmarking.HallmarkingType.DOUBLE);
    }

    @Test
    void whenUserHasNoAccessToTenantBAZG_thenThrowException() {
        final var positionId = UUID.randomUUID();
        this.storageHelper.store(this.positionContextGenerator.generate(pc -> pc
                                                                                .positionId(positionId)
                                                                                .controlOffice(ControlOffice.BASC)
                                                                       ));
        assertThrows(AccessDeniedException.class, () -> handlerUnderTest.process(positionId, new AuthorizationInfo(false, List.of(), List.of(Tenant.NE))));
    }

    @Test
    void whenPositionHasComplaintWithImmediateComplianceFalse_thenSubstractContestedPieces() {
        final var orderBusinessId = "orderBusinessId";
        final var orderId = UUID.randomUUID();
        final var expectedPieceCount = 5;
        final var expectedBatchCount = 1;
        final var hallmarking = this.hallmarkingGenerator.generate(h -> h
                                                                           .auditMetadata(new AuditMetadata())
                                                                  );
        final PositionContext positionContext = this.storageHelper.store(this.positionContextGenerator.generate(pc -> pc
                                                                                                                        .orderId(orderId)
                                                                                                                        .orderBusinessId(orderBusinessId)
                                                                                                                        .controlOffice(ControlOffice.BASC)
                                                                                                                        .hallmarkings(List.of(hallmarking))
                                                                                                               ));
        final Position position = positionGenerator.generate(p -> {
            p.setId(positionContext.getPositionId());
            p.setOrderBusinessId(orderBusinessId);
            p.setOrderId(orderId);
            p.setPieceCount(10);
            p.setBatchCount(2);
        });

        final Complaint complaint = complaintGenerator.generate(complaintBuilder -> complaintBuilder
                .positionId(position.getId())
                .immediateCompliance(false)
                .contestedPieceCount(5)
                .contestedBatchCount(1));

        when(getPositionsPort.getPositionById(position.getId())).thenReturn(position);
        when(getComplaintsPort.getAllByOrderId(orderId)).thenReturn(List.of(complaint));

        final GetHallmarkingPositionDetailUseCase.Output resultedOutput = handlerUnderTest.process(position.getId(), AuthorizationInfo.createCanAccessAll());

        assertThat(resultedOutput).isNotNull();
        assertThat(resultedOutput.position().getPieceCount()).isEqualTo(expectedPieceCount);
        assertThat(resultedOutput.position().getBatchCount()).isEqualTo(expectedBatchCount);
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
