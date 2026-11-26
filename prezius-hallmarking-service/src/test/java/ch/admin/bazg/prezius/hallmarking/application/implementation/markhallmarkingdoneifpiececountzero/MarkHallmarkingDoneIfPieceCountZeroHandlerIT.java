package ch.admin.bazg.prezius.hallmarking.application.implementation.markhallmarkingdoneifpiececountzero;


import ch.admin.bazg.prezius.hallmarking.application.ports.out.GetOrdersPort;
import ch.admin.bazg.prezius.hallmarking.application.ports.out.GetPositionsPort;
import ch.admin.bazg.prezius.hallmarking.application.ports.out.external.GetComplaintsPort;
import ch.admin.bazg.prezius.hallmarking.application.ports.out.message.PublishTransactionalEventsPort;
import ch.admin.bazg.prezius.hallmarking.domain.valueobject.Position;
import ch.admin.bazg.prezius.hallmarking.testenvironment.ITBase;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@AutoConfigureMockMvc
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
class MarkHallmarkingDoneIfPieceCountZeroHandlerIT extends ITBase {

    private final UUID POSITION_ID = UUID.randomUUID();
    private final UUID ORDER_ID = UUID.randomUUID();
    private final String ORDER_BUSINESS_ID = "ORDER_BUSINESS_ID";

    private final MarkHallmarkingDoneIfPieceCountZeroHandler handlerUnderTest;
    private final MockMvc mockMvc;

    @MockitoBean
    private GetPositionsPort getPositionsPort;
    @MockitoBean
    private GetComplaintsPort getComplaintsPort;
    @MockitoBean
    private final PublishTransactionalEventsPort publishTransactionalEventsPort;
    @MockitoBean
    private final GetOrdersPort getOrdersPort;

    @Test
    void whenAllPiecesAreMarkedAsNoPunchingAndImmediateComplianceIsFalse_thenMarkHallmarkingAsDone() {
        mockPosition(5, false);
        mockComplaint(5, false);

        handlerUnderTest.process(POSITION_ID);

        verify(publishTransactionalEventsPort).sendPositionHallmarkingDoneEvent(POSITION_ID);
    }

    @Test
    void whenPieceCountIsAlreadyZeroAndHallmarkingIsAlreadyDone_thenDoNotMarkHallmarkingAsDone() {
        mockPosition(0, true);

        handlerUnderTest.process(POSITION_ID);

        verify(publishTransactionalEventsPort, never()).sendPositionHallmarkingDoneEvent(any());
    }

    @Test
    void whenComplaintsImmediateComplianceIsNull_thenDoNotMarkHallmarkingAsDone() {
        mockPosition(5, false);
        mockComplaint(5, null);

        handlerUnderTest.process(POSITION_ID);

        verify(publishTransactionalEventsPort, never()).sendPositionHallmarkingDoneEvent(any());
    }

    @Test
    void whenComplaintsImmediateComplianceIsTrue_thenDoNotMarkHallmarkingAsDone() {
        mockPosition(5, false);
        mockComplaint(5, true);

        handlerUnderTest.process(POSITION_ID);

        verify(publishTransactionalEventsPort, never()).sendPositionHallmarkingDoneEvent(any());
    }

    @Test
    void whenNotAllPiecesAreMarkedAsNoPunchingAndImmediateComplianceIsFalse_thenDoNotMarkHallmarkingAsDone() {
        mockPosition(5, false);
        mockComplaint(4, false);

        handlerUnderTest.process(POSITION_ID);

        verify(publishTransactionalEventsPort, never()).sendPositionHallmarkingDoneEvent(any());
    }

    @Test
    void whenNoComplaintExistsForPositionAndPieceCountIsNotZero_thenDoNotMarkHallmarkingAsDone() {
        mockPosition(5, false);
        final var complaint = complaintGenerator.generate(c -> c
                .positionId(UUID.randomUUID())
                .contestedPieceCount(5)
                .immediateCompliance(false));
        when(getComplaintsPort.getAllByOrderId(ORDER_ID)).thenReturn(List.of(complaint));

        handlerUnderTest.process(POSITION_ID);

        verify(publishTransactionalEventsPort, never()).sendPositionHallmarkingDoneEvent(any());
    }

    private void mockPosition(final int pieceCount, final boolean hallmarkingDone) {
        final Position position = positionGenerator.generate(p -> {
                p.setId(POSITION_ID);
                p.setOrderBusinessId(ORDER_BUSINESS_ID);
                p.setPieceCount(pieceCount);
                p.setHallmarkingDone(hallmarkingDone);
                p.setOrderId(ORDER_ID);
        });
        when(getPositionsPort.getPositionById(POSITION_ID)).thenReturn(position);
    }

    private void mockComplaint(final int contestedPieceCount, final Boolean immediateCompliance) {
        final var complaint = complaintGenerator.generate(c -> c
                .positionId(POSITION_ID)
                .contestedPieceCount(contestedPieceCount)
                .immediateCompliance(immediateCompliance));
        when(getComplaintsPort.getAllByOrderId(ORDER_ID)).thenReturn(List.of(complaint));
    }
}