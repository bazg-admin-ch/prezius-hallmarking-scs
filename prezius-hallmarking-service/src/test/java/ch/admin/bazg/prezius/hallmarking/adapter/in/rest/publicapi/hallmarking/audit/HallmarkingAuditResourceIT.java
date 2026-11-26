package ch.admin.bazg.prezius.hallmarking.adapter.in.rest.publicapi.hallmarking.audit;

import ch.admin.bazg.prezius.common.audit.AuditMetadata;
import ch.admin.bazg.prezius.common.audit.AuditPublicDto;
import ch.admin.bazg.prezius.hallmarking.application.ports.in.query.GetLastModifiedHallmarkingQuery;
import ch.admin.bazg.prezius.hallmarking.domain.Hallmarking;
import ch.admin.bazg.prezius.hallmarking.testenvironment.ITBase;
import ch.admin.bit.jeap.security.resource.semanticAuthentication.SemanticApplicationRole;
import ch.admin.bit.jeap.security.resource.token.JeapAuthenticationToken;
import ch.admin.bit.jeap.security.test.resource.JeapAuthenticationTestTokenBuilder;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
class HallmarkingAuditResourceIT extends ITBase {

    private final MockMvc mockMvc;
    private final ObjectMapper objectMapper;

    @MockitoBean
    private GetLastModifiedHallmarkingQuery getLastModifiedHallmarkingQuery;

    private final String BASE_URL = "/api/public/orders/%s/modifications";
    private final String ORDER_BUSINESS_ID = "orderBusinessId";
    private static final String AUTHENTICATED_INTERMEDIARY_BUSINESS_PARTNER_ID = "1000131422";

    private final SemanticApplicationRole PREZIUS_HALLMARKING_READ_ROLE = SemanticApplicationRole.builder()
                                                                                                 .system("prezius")
                                                                                                 .tenant(null)
                                                                                                 .resource("hallmarking")
                                                                                                 .operation("read")
                                                                                                 .build();
    private final SemanticApplicationRole PREZIUS_HALLMARKING_READ_WITH_TENANT = SemanticApplicationRole.builder()
                                                                                                        .system("prezius")
                                                                                                        .tenant("BAZG")
                                                                                                        .resource("hallmarking")
                                                                                                        .operation("read")
                                                                                                        .build();

    @Test
    void getRecentAuditDataOfHallmarkingsByOrderId_hallmarkingsExistsForOrder_thenReturnRecentAuditData() {
        final Hallmarking expectedRecentHallmarking = this.hallmarkingGenerator.generate(
                h -> h.auditMetadata(this.auditMetadataGenerator.generate(auditData -> auditData.setModifiedDate(LocalDateTime.now()))));

        when(this.getLastModifiedHallmarkingQuery.get(ORDER_BUSINESS_ID)).thenReturn(Optional.of(expectedRecentHallmarking));

        final JeapAuthenticationToken jeapAuthenticationToken = JeapAuthenticationTestTokenBuilder.create().withUserRoles(PREZIUS_HALLMARKING_READ_ROLE).build();

        assertDoesNotThrow(() -> {
            final MockHttpServletResponse response = this.mockMvc.perform(get(BASE_URL.formatted(ORDER_BUSINESS_ID))
                                                                                  .with(authentication(jeapAuthenticationToken)))
                                                                 .andExpect(status().isOk())
                                                                 .andReturn().getResponse();

            final AuditPublicDto result = objectMapper.readValue(response.getContentAsString(), new TypeReference<>() {});

            final AuditMetadata expectedAuditMetadata = expectedRecentHallmarking.getAuditMetadata();
            assertThat(result.fullName()).isEqualTo(expectedAuditMetadata.getModifiedBy().getFullName());
            assertThat(result.preferredUsername()).isEqualTo(expectedAuditMetadata.getModifiedBy().getPreferredUsername());
            assertThat(result.system()).isEqualTo(expectedAuditMetadata.getModifiedBy().isSystem());
            assertThat(result.modifiedDate()).isEqualTo(expectedAuditMetadata.getModifiedDate());
        });
    }

    @Test
    void getRecentAuditDataOfHallmarkingsByOrderId_whenHallmarkingsDoesNotExistsForOrder_thenReturnEmptyResponse() {
        when(this.getLastModifiedHallmarkingQuery.get(ORDER_BUSINESS_ID)).thenReturn(Optional.empty());

        final JeapAuthenticationToken jeapAuthenticationToken = JeapAuthenticationTestTokenBuilder.create().withUserRoles(PREZIUS_HALLMARKING_READ_ROLE).build();

        assertDoesNotThrow(() -> {
            final MockHttpServletResponse response = this.mockMvc.perform(get(BASE_URL.formatted(ORDER_BUSINESS_ID))
                            .with(authentication(jeapAuthenticationToken)))
                    .andExpect(status().isOk())
                    .andReturn().getResponse();
            assertThat(response.getContentAsString()).isEmpty();
        });
    }

    @Test
    void getRecentAuditDataOfHallmarkingsByOrderId_userIsBP_returnForbidden() {
        final JeapAuthenticationToken jeapAuthenticationToken = JeapAuthenticationTestTokenBuilder
                .create()
                .withBusinessPartnerRoles(AUTHENTICATED_INTERMEDIARY_BUSINESS_PARTNER_ID, PREZIUS_HALLMARKING_READ_ROLE)
                .build();

        assertDoesNotThrow(() -> {
            this.mockMvc.perform(get(BASE_URL.formatted(ORDER_BUSINESS_ID))
                                         .with(authentication(jeapAuthenticationToken)))
                        .andExpect(status().isForbidden())
                        .andReturn().getResponse();
        });
    }

    @Test
    void getRecentAuditDataOfHallmarkingsByOrderId_userIsFromControllOffice_returnForbidden() {
        final JeapAuthenticationToken jeapAuthenticationToken = JeapAuthenticationTestTokenBuilder
                .create()
                .withUserRoles(PREZIUS_HALLMARKING_READ_WITH_TENANT)
                .build();

        assertDoesNotThrow(() -> {
            this.mockMvc.perform(get(BASE_URL.formatted(ORDER_BUSINESS_ID))
                                         .with(authentication(jeapAuthenticationToken)))
                        .andExpect(status().isForbidden())
                        .andReturn().getResponse();
        });
    }

}
