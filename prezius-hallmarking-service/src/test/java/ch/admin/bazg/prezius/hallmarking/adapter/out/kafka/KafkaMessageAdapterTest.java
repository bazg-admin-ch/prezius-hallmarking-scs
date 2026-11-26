package ch.admin.bazg.prezius.hallmarking.adapter.out.kafka;

import ch.admin.bazg.prezius.PreziusPositionHallmarkingDoneEvent;
import ch.admin.bit.jeap.messaging.transactionaloutbox.outbox.TransactionalOutbox;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class KafkaMessageAdapterTest {

    @Mock
    private TransactionalOutbox transactionalOutbox;

    @InjectMocks
    private KafkaMessageAdapter adapterUnderTest;

    @Test
    void whenSendPositionHallmarkingDoneEventIsCalled_thenCallTransactionalOutbox() {
        final UUID positionId = UUID.randomUUID();
        adapterUnderTest.sendPositionHallmarkingDoneEvent(positionId);
        final ArgumentCaptor<PreziusPositionHallmarkingDoneEvent> eventArgumentCaptor = ArgumentCaptor.forClass(
                PreziusPositionHallmarkingDoneEvent.class);
        verify(transactionalOutbox).sendMessage(eventArgumentCaptor.capture(), eq(PreziusPositionHallmarkingDoneEvent.TypeRef.DEFAULT_TOPIC));
        assertThat(eventArgumentCaptor.getValue().getReferences().getPositionReference().getPositionId()).isEqualTo(positionId.toString());
    }
}
