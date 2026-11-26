package ch.admin.bazg.prezius.hallmarking.adapter.in.rest.publicapi.hallmarking.audit;

import ch.admin.bazg.prezius.common.audit.AuditMetadata;
import ch.admin.bazg.prezius.common.audit.AuditPublicDto;
import ch.admin.bazg.prezius.common.audit.UserAuditMetadata;
import ch.admin.bazg.prezius.hallmarking.domain.Hallmarking;
import ch.admin.bazg.prezius.hallmarking.generator.dto.HallmarkingGenerator;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
@SpringBootTest(classes = {HallmarkingAuditPublicRestDtoMapperImpl.class, HallmarkingGenerator.class})
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
class HallmarkingAuditPublicRestDtoMapperTest {

    private final HallmarkingGenerator hallmarkingGenerator;
    private final HallmarkingAuditPublicRestDtoMapper hallmarkingAuditPublicRestDtoMapper;

    @Test
    void toRestDto_whenModelWithAuditPassed_thenMapToDto() {
        final AuditMetadata expectedAuditMetadata = new AuditMetadata(
                new UserAuditMetadata("fullname", "pun", false),
                LocalDateTime.now()
        );
        final Hallmarking hallmarking = hallmarkingGenerator.generate(h -> h.auditMetadata(expectedAuditMetadata));

        final AuditPublicDto mappedHallmarkingAuditPublicDto = hallmarkingAuditPublicRestDtoMapper.toRestDto(hallmarking);

        assertThat(mappedHallmarkingAuditPublicDto.fullName()).isEqualTo(expectedAuditMetadata.getModifiedBy().getFullName());
        assertThat(mappedHallmarkingAuditPublicDto.preferredUsername()).isEqualTo(expectedAuditMetadata.getModifiedBy().getPreferredUsername());
        assertThat(mappedHallmarkingAuditPublicDto.system()).isEqualTo(expectedAuditMetadata.getModifiedBy().isSystem());
        assertThat(mappedHallmarkingAuditPublicDto.modifiedDate()).isEqualTo(expectedAuditMetadata.getModifiedDate());
    }

    @Test
    void toRestDto_whenModelWithNullAuditDataPassed_thenMapToDtoWithNullValues() {

        final Hallmarking hallmarking = hallmarkingGenerator.generate(h -> h.auditMetadata(new AuditMetadata()));

        final AuditPublicDto mappedHallmarkingAuditPublicDto = hallmarkingAuditPublicRestDtoMapper.toRestDto(hallmarking);

        assertThat(mappedHallmarkingAuditPublicDto.fullName()).isNull();
        assertThat(mappedHallmarkingAuditPublicDto.preferredUsername()).isNull();
        assertThat(mappedHallmarkingAuditPublicDto.system()).isFalse();
        assertThat(mappedHallmarkingAuditPublicDto.modifiedDate()).isNull();
    }
}
