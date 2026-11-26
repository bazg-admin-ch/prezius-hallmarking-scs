package ch.admin.bazg.prezius.hallmarking.adapter.in.rest.ui.hallmarking.create;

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
@SpringBootTest(classes = CreateHallmarkingRequestMapperImpl.class)
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
class CreateHallmarkingRequestMapperTest {

    private final CreateHallmarkingRequestMapper createHallmarkingRequestMapper;

    @Test
    void toInput_whenDtoPassed_thenMapToInput() {
        final var authInfo = AuthorizationInfo.createCanAccessAll();
        final var dto = new HallmarkingCreationDto(UUID.randomUUID(), Hallmarking.HallmarkingType.DOUBLE, Hallmarking.HallmarkingMethod.MECHANICAL, "667");

        final var mapped = createHallmarkingRequestMapper.toInput(dto, authInfo);

        assertThat(mapped.positionId()).isEqualTo(dto.positionId());
        assertThat(mapped.hallmarkingMethod()).isEqualTo(dto.hallmarkingMethod());
        assertThat(mapped.hallmarkingType()).isEqualTo(dto.hallmarkingType());
        assertThat(mapped.hallmarkingToolReference()).isEqualTo(dto.hallmarkingToolReference());
        assertThat(mapped.authorizationInfo()).isEqualTo(authInfo);
    }
}
