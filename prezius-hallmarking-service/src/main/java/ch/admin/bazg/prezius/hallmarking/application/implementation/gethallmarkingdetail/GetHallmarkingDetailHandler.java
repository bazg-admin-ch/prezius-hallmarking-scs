package ch.admin.bazg.prezius.hallmarking.application.implementation.gethallmarkingdetail;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.hallmarking.application.ports.in.usecase.GetHallmarkingPositionDetailUseCase;
import ch.admin.bazg.prezius.hallmarking.application.ports.out.GetPositionsPort;
import ch.admin.bazg.prezius.hallmarking.application.ports.out.external.GetComplaintsPort;
import ch.admin.bazg.prezius.hallmarking.application.ports.out.persistence.GetHallmarkingsPort;
import ch.admin.bazg.prezius.hallmarking.application.service.PositionContextAccessibilityService;
import ch.admin.bazg.prezius.hallmarking.domain.Hallmarking;
import ch.admin.bazg.prezius.hallmarking.domain.valueobject.Complaint;
import ch.admin.bazg.prezius.hallmarking.domain.valueobject.Position;
import ch.admin.bit.jeap.db.tx.TransactionalReadReplica;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static ch.admin.bazg.prezius.hallmarking.application.service.HallmarkingSummaryUtil.getSummaryOfHallmarkingMethods;
import static ch.admin.bazg.prezius.hallmarking.application.service.HallmarkingSummaryUtil.getSummaryOfHallmarkingTypes;
import static java.util.stream.Collectors.toMap;

@Component
@TransactionalReadReplica
@RequiredArgsConstructor
class GetHallmarkingDetailHandler implements GetHallmarkingPositionDetailUseCase {

    private final GetPositionsPort getPositionsPort;
    private final PositionContextAccessibilityService positionContextAccessibilityService;
    private final GetHallmarkingsPort getHallmarkingsPort;
    private final GetComplaintsPort getComplaintsPort;

    @Override
    public Output process(final UUID positionId, final AuthorizationInfo authorizationInfo) {
        positionContextAccessibilityService.validateAccessibilityByPositionId(positionId, authorizationInfo);
        final Position position = getPositionsPort.getPositionById(positionId);
        final List<Hallmarking> hallmarkings = getHallmarkingsPort.findByPositionId(positionId);
        final Map<UUID, Complaint> complaints = groupComplaintByPosition(getComplaintsPort.getAllByOrderId(position.getOrderId()));
        substractContestedPieces(position, complaints.get(position.getId()));
        return buildOutput(position, hallmarkings);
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

    private Output buildOutput(final Position position, final List<Hallmarking> hallmarkings) {
        return Output.builder()
                     .position(position)
                     .hallmarkingList(hallmarkings)
                     .hallmarkingType(getSummaryOfHallmarkingTypes(hallmarkings))
                     .hallmarkingMethod(getSummaryOfHallmarkingMethods(hallmarkings))
                     .build();
    }
}
