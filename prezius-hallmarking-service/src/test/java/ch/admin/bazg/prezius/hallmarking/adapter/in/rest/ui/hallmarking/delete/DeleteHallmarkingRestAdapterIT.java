package ch.admin.bazg.prezius.hallmarking.adapter.in.rest.ui.hallmarking.delete;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.common.domain.order.Tenant;
import ch.admin.bazg.prezius.hallmarking.application.ports.in.usecase.DeleteHallmarkingUseCase;
import ch.admin.bazg.prezius.hallmarking.testenvironment.ITBase;
import ch.admin.bit.jeap.security.resource.semanticAuthentication.SemanticApplicationRole;
import ch.admin.bit.jeap.security.resource.token.JeapAuthenticationToken;
import ch.admin.bit.jeap.security.test.resource.JeapAuthenticationTestTokenBuilder;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
class DeleteHallmarkingRestAdapterIT extends ITBase {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DeleteHallmarkingUseCase deleteHallmarkingUseCase;

    private static final SemanticApplicationRole HALLMARKING_DELETE_ROLE = SemanticApplicationRole.builder()
                                                                                                  .system("prezius")
                                                                                                  .tenant(Tenant.BAZG.name())
                                                                                                  .resource("hallmarking")
                                                                                                  .operation("delete")
                                                                                                  .build();

    private static final SemanticApplicationRole PREZIUS_TEST_ROLE = SemanticApplicationRole.builder()
                                                                                            .system("prezius")
                                                                                            .resource("hallmarking")
                                                                                            .operation("test")
                                                                                            .build();

    private static final String BP_ID = "BP455";

    private static final String TEMPLATED_URI = "/api/ui/hallmarkings/%s";

    @Test
    void whenValidPathParameter_thenCallUseCaseAndReturnStatusOK() {
        final UUID hallmarkingId = UUID.randomUUID();
        final JeapAuthenticationToken authenticationToken = JeapAuthenticationTestTokenBuilder
                .create()
                .withUserRoles(HALLMARKING_DELETE_ROLE)
                .build();

        assertDoesNotThrow(() -> this.mockMvc
                                   .perform(delete(TEMPLATED_URI.formatted(hallmarkingId))
                                                    .with(authentication(authenticationToken))
                                           )
                                   .andExpect(status().isOk())
                          );
        verify(deleteHallmarkingUseCase).process(hallmarkingId, new AuthorizationInfo(false, List.of(), List.of(Tenant.BAZG)));
    }

    @Test
    void whenAuthenticatedAsBusinessPartner_thenReturnForbidden() {
        final JeapAuthenticationToken authenticationToken = JeapAuthenticationTestTokenBuilder
                .create()
                .withBusinessPartnerRoles(BP_ID, HALLMARKING_DELETE_ROLE)
                .build();

        assertDoesNotThrow(() -> this.mockMvc
                                   .perform(delete(TEMPLATED_URI.formatted(UUID.randomUUID()))
                                                    .with(authentication(authenticationToken))
                                           )
                                   .andExpect(status().isForbidden())
                          );
        verify(deleteHallmarkingUseCase, never()).process(any(), any());
    }

    @Test
    void whenAuthenticatedButMissingCorrectRole_thenReturnForbidden() {
        final JeapAuthenticationToken authenticationToken = JeapAuthenticationTestTokenBuilder
                .create()
                .withUserRoles(PREZIUS_TEST_ROLE)
                .build();

        assertDoesNotThrow(() -> this.mockMvc
                                   .perform(delete(TEMPLATED_URI.formatted(UUID.randomUUID()))
                                                    .with(authentication(authenticationToken))
                                           )
                                   .andExpect(status().isForbidden())
                          );
        verify(deleteHallmarkingUseCase, never()).process(any(), any());
    }
}
