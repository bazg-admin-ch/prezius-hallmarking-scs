package ch.admin.bazg.prezius.hallmarking.application.implementation.getpositionhallmarking;

import ch.admin.bazg.prezius.common.audit.AuditMetadata;
import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.common.domain.order.RiskProfile;
import ch.admin.bazg.prezius.common.domain.order.Tenant;
import ch.admin.bazg.prezius.hallmarking.application.ports.in.usecase.GetPositionHallmarkingUseCase;
import ch.admin.bazg.prezius.hallmarking.application.ports.out.GetOrdersPort;
import ch.admin.bazg.prezius.hallmarking.application.ports.out.GetPositionsPort;
import ch.admin.bazg.prezius.hallmarking.application.ports.out.external.GetComplaintsPort;
import ch.admin.bazg.prezius.hallmarking.domain.Hallmarking;
import ch.admin.bazg.prezius.hallmarking.domain.PositionContext;
import ch.admin.bazg.prezius.hallmarking.domain.valueobject.Complaint;
import ch.admin.bazg.prezius.hallmarking.domain.valueobject.Order;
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
class GetPositionHallmarkingHandlerIT extends ITBase {

    @MockitoBean
    private GetOrdersPort getOrdersPort;

    @MockitoBean
    private GetPositionsPort getPositionsPort;

    @MockitoBean
    private GetComplaintsPort getComplaintsPort;

    private final GetPositionHallmarkingHandler handlerUnderTest;

    @Test
    void whenHallmarkingExists_thenReturnCorrectOutput() {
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

        final Order order = orderGenerator.generate(o -> {
            o.setId(orderBusinessId);
            o.setPositions(List.of(position));
            o.setRiskProfile(RiskProfile.LOW);
        });

        final Complaint complaint = complaintGenerator.generate(complaintBuilder -> complaintBuilder.positionId(position.getId()));

        when(getOrdersPort.getOrderById(orderId)).thenReturn(order);
        when(getComplaintsPort.getAllByOrderId(orderId)).thenReturn(List.of(complaint));

        final List<GetPositionHallmarkingUseCase.Output> outputList = handlerUnderTest.process(orderId, AuthorizationInfo.createCanAccessAll());

        assertThat(outputList).hasSize(1);
        assertThat(outputList.getFirst().position()).isEqualTo(position);
        assertThat(outputList.getFirst().hallmarkingMethod()).isEqualTo(Hallmarking.HallmarkingMethod.MECHANICAL);
        assertThat(outputList.getFirst().hallmarkingType()).isEqualTo(Hallmarking.HallmarkingType.DOUBLE);
        assertThat(outputList.getFirst().singleMechanicalHallmarkingCount()).isZero();
        assertThat(outputList.getFirst().doubleMechanicalHallmarkingCount()).isOne();
        assertThat(outputList.getFirst().singleLaserHallmarkingCount()).isZero();
        assertThat(outputList.getFirst().doubleLaserHallmarkingCount()).isZero();
        assertThat(outputList.getFirst().hallmarkable()).isTrue();
    }

    @Test
    void whenUserHasNoAccessToTenantBAZG_thenThrowException() {
        final var orderBusinessId = "orderBusinessId";
        final var orderId = UUID.randomUUID();
        this.storageHelper.store(this.positionContextGenerator.generate(pc -> pc
                                                                                .orderId(orderId)
                                                                                .orderBusinessId(orderBusinessId)
                                                                                .controlOffice(ControlOffice.BASC)
                                                                       ));

        final Order order = orderGenerator.generate(o -> o.setId(orderBusinessId));

        when(getOrdersPort.getOrderById(orderId)).thenReturn(order);

        assertThrows(AccessDeniedException.class, () -> handlerUnderTest.process(orderId, new AuthorizationInfo(false, List.of(), List.of(Tenant.NE))));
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
            p.setPieceCount(10);
            p.setBatchCount(2);
        });

        final Order order = orderGenerator.generate(o -> {
            o.setId(orderBusinessId);
            o.setPositions(List.of(position));
            o.setRiskProfile(RiskProfile.LOW);
        });

        final Complaint complaint = complaintGenerator.generate(complaintBuilder -> complaintBuilder
                .positionId(position.getId())
                .immediateCompliance(false)
                .contestedPieceCount(5)
                .contestedBatchCount(1));

        when(getOrdersPort.getOrderById(orderId)).thenReturn(order);
        when(getComplaintsPort.getAllByOrderId(orderId)).thenReturn(List.of(complaint));

        final List<GetPositionHallmarkingUseCase.Output> outputList = handlerUnderTest.process(orderId, AuthorizationInfo.createCanAccessAll());

        assertThat(outputList).hasSize(1);
        assertThat(outputList.getFirst().position().getPieceCount()).isEqualTo(expectedPieceCount);
        assertThat(outputList.getFirst().position().getBatchCount()).isEqualTo(expectedBatchCount);
    }

    @Test
    void whenRiskProfileFromOrderIsHighAndFormalExamIsNotDone_thenSetHallmarkableToFalse() {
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
        final Position position = positionGenerator.generate(p -> {
            p.setId(positionContext.getPositionId());
            p.setFormalExamDone(false);
        });

        final Order order = orderGenerator.generate(o -> {
            o.setId(orderBusinessId);
            o.setPositions(List.of(position));
            o.setRiskProfile(RiskProfile.HIGH);
        });

        final Complaint complaint = complaintGenerator.generate(complaintBuilder -> complaintBuilder.positionId(position.getId()));

        when(getOrdersPort.getOrderById(orderId)).thenReturn(order);
        when(getComplaintsPort.getAllByOrderId(orderId)).thenReturn(List.of(complaint));

        final List<GetPositionHallmarkingUseCase.Output> outputList = handlerUnderTest.process(orderId, AuthorizationInfo.createCanAccessAll());

        assertThat(outputList).hasSize(1);
        assertThat(outputList.getFirst().hallmarkable()).isFalse();
    }

    @Test
    void whenOrderIdIsNull_thenThrowException() {
        assertThrows(ConstraintViolationException.class, () -> handlerUnderTest.process(null, AuthorizationInfo.createCanAccessAll()));
    }

    @Test
    void whenAuthorizationInfoIsNull_thenThrowException() {
        assertThrows(ConstraintViolationException.class, () -> handlerUnderTest.process(UUID.randomUUID(), null));
    }
}
