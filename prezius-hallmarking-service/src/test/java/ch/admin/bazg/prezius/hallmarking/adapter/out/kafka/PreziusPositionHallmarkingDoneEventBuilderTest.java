package ch.admin.bazg.prezius.hallmarking.adapter.out.kafka;

import ch.admin.bazg.prezius.PreziusPositionHallmarkingDoneEvent;
import ch.admin.bit.jeap.messaging.avro.AvroMessageBuilderException;
import ch.admin.bit.jeap.messaging.avro.security.AvroClassSecurity;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PreziusPositionHallmarkingDoneEventBuilderTest {

    private final String IDEMPOTENCE_ID = "idempotenceId";

    @BeforeAll
    static void installAvroClassWhitelist() {
        AvroClassSecurity.installDefaultIfMissing();
    }

    @Test
    void build_whenParametersAreCorrect_thenBuildTheEvent() {
        final UUID positionId = UUID.randomUUID();

        final PreziusPositionHallmarkingDoneEvent event = PreziusPositionHallmarkingDoneEventBuilder
                .create()
                .positionId(positionId)
                .idempotenceId(this.IDEMPOTENCE_ID)
                .build();

        assertThat(event.getIdentity().getIdempotenceId()).isEqualTo(this.IDEMPOTENCE_ID);
    }

    @Test
    void build_whenPositionIdIsNull_thenThrowAvroMessageBuilderException() {
        final PreziusPositionHallmarkingDoneEventBuilder builder = PreziusPositionHallmarkingDoneEventBuilder
                .create()
                .positionId(null)
                .idempotenceId(this.IDEMPOTENCE_ID);

        assertThrows(AvroMessageBuilderException.class, builder::build);
    }

    @Test
    void build_whenIdempotenceIdIsNull_thenThrowAvroMessageBuilderException() {
        final UUID positionId = UUID.randomUUID();

        assertThrows(AvroMessageBuilderException.class, () -> PreziusPositionHallmarkingDoneEventBuilder
                .create()
                .positionId(positionId)
                .idempotenceId(null));
    }
}
