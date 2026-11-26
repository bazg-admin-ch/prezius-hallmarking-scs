package ch.admin.bazg.prezius.hallmarking.application.implementation.getpositionhallmarking;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.common.domain.order.RiskProfile;
import ch.admin.bazg.prezius.hallmarking.application.ports.in.usecase.GetPositionHallmarkingUseCase;
import ch.admin.bazg.prezius.hallmarking.application.ports.out.GetOrdersPort;
import ch.admin.bazg.prezius.hallmarking.application.ports.out.external.GetComplaintsPort;
import ch.admin.bazg.prezius.hallmarking.application.ports.out.persistence.GetHallmarkingsPort;
import ch.admin.bazg.prezius.hallmarking.application.service.PositionContextAccessibilityService;
import ch.admin.bazg.prezius.hallmarking.domain.Hallmarking;
import ch.admin.bazg.prezius.hallmarking.domain.valueobject.Complaint;
import ch.admin.bazg.prezius.hallmarking.domain.valueobject.Order;
import ch.admin.bazg.prezius.hallmarking.domain.valueobject.Position;
import ch.admin.bit.jeap.db.tx.TransactionalReadReplica;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;

import static ch.admin.bazg.prezius.hallmarking.application.service.HallmarkingSummaryUtil.getSummaryOfHallmarkingMethods;
import static ch.admin.bazg.prezius.hallmarking.application.service.HallmarkingSummaryUtil.getSummaryOfHallmarkingTypes;
import static ch.admin.bazg.prezius.hallmarking.domain.Hallmarking.HallmarkingMethod.LASER;
import static ch.admin.bazg.prezius.hallmarking.domain.Hallmarking.HallmarkingMethod.MECHANICAL;
import static ch.admin.bazg.prezius.hallmarking.domain.Hallmarking.HallmarkingType.DOUBLE;
import static java.util.stream.Collectors.toMap;

@Component
@TransactionalReadReplica
@RequiredArgsConstructor
class GetPositionHallmarkingHandler implements GetPositionHallmarkingUseCase {
    private final GetOrdersPort getOrdersPort;
    private final PositionContextAccessibilityService positionContextAccessibilityService;
    private final GetHallmarkingsPort getHallmarkingsPort;
    private final GetComplaintsPort getComplaintsPort;

    @Override
    public List<Output> process(final UUID orderId, final AuthorizationInfo authorizationInfo) {
        final Order order = getOrdersPort.getOrderById(orderId);
        positionContextAccessibilityService.validateAccessibilityByOrderBusinessId(order.getId(), authorizationInfo);
        final Map<UUID, List<Hallmarking>> hallmarkingsPerPosition = getHallmarkingsPort.findByOrderIdPerPosition(orderId);
        final Map<UUID, Complaint> complaints = groupComplaintByPosition(getComplaintsPort.getAllByOrderId(orderId));

        return order.getPositions()
                    .stream()
                    .map(position -> {
                        substractContestedPieces(position, complaints.get(position.getId()));
                        return combineHallmarkingAndPositionInfo(position,
                                                                 hallmarkingsPerPosition.getOrDefault(position.getId(), List.of()),
                                                                 canPositionBeHallmarked(order, position));
                    })
                    .toList();
    }

    private Map<UUID, Complaint> groupComplaintByPosition(final List<Complaint> complaintList) {
        return complaintList.stream().collect(toMap(Complaint::positionId, complaint -> complaint));
    }

    private void substractContestedPieces(final Position position, final Complaint complaint) {
        if (complaint != null && Boolean.FALSE.equals(complaint.immediateCompliance())) {
            position.setBatchCount(position.getBatchCount() - complaint.contestedBatchCount());
            position.setPieceCount(position.getPieceCount() - complaint.contestedPieceCount());
        }
    }

    private Output combineHallmarkingAndPositionInfo(final Position position,
                                                     final List<Hallmarking> hallmarkingsPerPosition,
                                                     final boolean hallmarkable) {
        return Output.builder()
                     .position(position)
                     .hallmarkingType(getSummaryOfHallmarkingTypes(hallmarkingsPerPosition))
                     .hallmarkingMethod(getSummaryOfHallmarkingMethods(hallmarkingsPerPosition))
                     .singleMechanicalHallmarkingCount(
                             hallmarkingCount(hallmarkingsPerPosition, MECHANICAL, h -> h.getHallmarkingType() != DOUBLE))
                     .doubleMechanicalHallmarkingCount(
                             hallmarkingCount(hallmarkingsPerPosition, MECHANICAL, h -> h.getHallmarkingType() == DOUBLE))
                     .singleLaserHallmarkingCount(
                             hallmarkingCount(hallmarkingsPerPosition, LASER, h -> h.getHallmarkingType() != DOUBLE))
                     .doubleLaserHallmarkingCount(
                             hallmarkingCount(hallmarkingsPerPosition, LASER, h -> h.getHallmarkingType() == DOUBLE))
                     .hallmarkable(hallmarkable)
                     .build();
    }

    private int hallmarkingCount(final List<Hallmarking> hallmarkingList, final Hallmarking.HallmarkingMethod method, final Predicate<Hallmarking> typePredicate) {
        return (int) hallmarkingList
                .stream()
                .filter(typePredicate)
                .filter(hallmarking -> hallmarking.getHallmarkingMethod() == method)
                .count();
    }

    private boolean canPositionBeHallmarked(final Order order, final Position position) {
        return order.getRiskProfile() == RiskProfile.LOW
                || (position.isFormalExamDone() &&
                position.isMaterialExamDone() &&
                position.isValidationDone() &&
                position.isComplaintResolved()
        );
    }
}
