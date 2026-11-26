package ch.admin.bazg.prezius.hallmarking.adapter.in.rest.ui.hallmarking.update;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.hallmarking.domain.Hallmarking;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
@SpringBootTest(classes = UpdateHallmarkingRequestMapperImpl.class)
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
class UpdateHallmarkingRequestMapperTest {

    private final UpdateHallmarkingRequestMapper updateHallmarkingRequestMapper;

    @Test
    void whenDtoPassed_thenMapToInput() {
        final var authInfo = AuthorizationInfo.createCanAccessAll();
        final var hallmarkingId = UUID.randomUUID();
        final var dto = new UpdateHallmarkingRequestDto(Hallmarking.HallmarkingType.DOUBLE,
                                                        Hallmarking.HallmarkingMethod.MECHANICAL,
                                                        "toolReference");

        final var mapped = updateHallmarkingRequestMapper.toInput(hallmarkingId, dto, authInfo);

        assertThat(mapped.hallmarkingId()).isEqualTo(hallmarkingId);
        assertThat(mapped.hallmarkingMethod()).isEqualTo(dto.hallmarkingMethod());
        assertThat(mapped.hallmarkingType()).isEqualTo(dto.hallmarkingType());
        assertThat(mapped.hallmarkingToolReference()).isEqualTo(dto.hallmarkingToolReference());
        assertThat(mapped.authorizationInfo()).isEqualTo(authInfo);
    }
}
