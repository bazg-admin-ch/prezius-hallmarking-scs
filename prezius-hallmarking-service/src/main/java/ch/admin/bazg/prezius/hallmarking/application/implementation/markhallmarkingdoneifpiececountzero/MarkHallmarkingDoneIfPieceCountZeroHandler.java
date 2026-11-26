package ch.admin.bazg.prezius.hallmarking.application.implementation.markhallmarkingdoneifpiececountzero;

import ch.admin.bazg.prezius.hallmarking.application.ports.in.usecase.MarkHallmarkingDoneIfPieceCountZeroUseCase;
import ch.admin.bazg.prezius.hallmarking.application.ports.out.GetPositionsPort;
import ch.admin.bazg.prezius.hallmarking.application.ports.out.external.GetComplaintsPort;
import ch.admin.bazg.prezius.hallmarking.application.ports.out.message.PublishTransactionalEventsPort;
import ch.admin.bazg.prezius.hallmarking.domain.valueobject.Complaint;
import ch.admin.bazg.prezius.hallmarking.domain.valueobject.Position;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
class MarkHallmarkingDoneIfPieceCountZeroHandler implements MarkHallmarkingDoneIfPieceCountZeroUseCase {

    private final GetPositionsPort getPositionsPort;
    private final GetComplaintsPort getComplaintsPort;
    private final PublishTransactionalEventsPort publishTransactionalEventsPort;

    @Override
    @Transactional
    public void process(final UUID positionId) {
        final Position position = getPositionsPort.getPositionById(positionId);
        if(position.isHallmarkingDone()) {
            return;
        }

        final List<Complaint> complaints = getComplaintsPort.getAllByOrderId(position.getOrderId());
        final Optional<Complaint> complaint = complaints.stream()
                .filter(c -> c.positionId().equals(positionId))
                .findFirst();
        final int contestedPieceCount = complaint.isPresent() && Boolean.FALSE.equals(complaint.get().immediateCompliance())
                ? complaint.get().contestedPieceCount() : 0;

        if(position.getPieceCount() - contestedPieceCount == 0) {
            publishTransactionalEventsPort.sendPositionHallmarkingDoneEvent(positionId);
        }
    }
}
