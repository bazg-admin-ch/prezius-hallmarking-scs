package ch.admin.bazg.prezius.hallmarking.adapter.in.kafka;

import ch.admin.bazg.prezius.BatchCancelledOrderReference;
import ch.admin.bazg.prezius.BatchReference;
import ch.admin.bazg.prezius.OrderReference;
import ch.admin.bazg.prezius.PreziusBatchCancelledEvent;
import ch.admin.bazg.prezius.PreziusBatchCancelledEventReferences;
import ch.admin.bazg.prezius.hallmarking.application.ports.in.usecase.DeleteHallmarkingsAndPositionContextUseCase;
import ch.admin.bit.jeap.domainevent.avro.AvroDomainEventIdentity;
import ch.admin.bit.jeap.domainevent.avro.AvroDomainEventPublisher;
import ch.admin.bit.jeap.domainevent.avro.AvroDomainEventType;
import ch.admin.bit.jeap.messaging.avro.security.AvroClassSecurity;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.UUID;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class PreziusBatchCancelledEventAdapterTest {

    @Mock
    private DeleteHallmarkingsAndPositionContextUseCase deleteHallmarkingsAndPositionContextUseCase;
    @InjectMocks
    private PreziusBatchCancelledEventAdapter adapterUnderTest;

    @BeforeAll
    static void installAvroClassWhitelist() {
        AvroClassSecurity.installDefaultIfMissing();
    }

    @Test
    void process_validEventReceived_thenCallUseCase() {
        final var orderType = "HALLMARKING";
        final var positionId = UUID.randomUUID();

        adapterUnderTest.process(createEvent(positionId, orderType));

        verify(deleteHallmarkingsAndPositionContextUseCase).process(positionId, orderType);
    }

    public PreziusBatchCancelledEvent createEvent(final UUID positionId, final String orderType) {
        return PreziusBatchCancelledEvent.newBuilder()
                .setReferences(PreziusBatchCancelledEventReferences.newBuilder()
                        .setOrderReference(OrderReference.newBuilder()
                                .setOrderId("obid")
                                .setType(orderType)
                                .build())
                        .setOrderRef(BatchCancelledOrderReference.newBuilder()
                                .setOrderBusinessId("obid")
                                .setOrderId(UUID.randomUUID().toString())
                                .setType(orderType)
                                .build())
                        .setBatchReference(BatchReference.newBuilder()
                                .setBatchId(positionId.toString())
                                .build())
                        .build())
                .setIdentity(AvroDomainEventIdentity.newBuilder()
                        .setEventId("eventId")
                        .setIdempotenceId("idempotentId")
                        .setCreated(Instant.now())
                        .build())
                .setType(AvroDomainEventType.newBuilder().setName("prezius").setVersion("1").build())
                .setPublisher(AvroDomainEventPublisher.newBuilder().setSystem("system").setService("service").build())
                .setDomainEventVersion("version")
                .build();
    }
}