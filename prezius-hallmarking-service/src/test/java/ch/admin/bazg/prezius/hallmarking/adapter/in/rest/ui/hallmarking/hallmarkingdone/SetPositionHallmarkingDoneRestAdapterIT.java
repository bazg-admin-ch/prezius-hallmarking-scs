package ch.admin.bazg.prezius.hallmarking.adapter.in.rest.ui.hallmarking.hallmarkingdone;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.common.domain.order.Tenant;
import ch.admin.bazg.prezius.hallmarking.application.ports.in.usecase.SetPositionHallmarkingDoneUseCase;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
class SetPositionHallmarkingDoneRestAdapterIT extends ITBase {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SetPositionHallmarkingDoneUseCase setPositionHallmarkingDoneUseCase;

    private static final SemanticApplicationRole HALLMARKING_UPDATE_ROLE = SemanticApplicationRole.builder()
                                                                                                  .system("prezius")
                                                                                                  .tenant(Tenant.BAZG.name())
                                                                                                  .resource("hallmarking")
                                                                                                  .operation("update")
                                                                                                  .build();

    private static final SemanticApplicationRole ORDER_READ_ROLE = SemanticApplicationRole.builder()
                                                                                          .system("prezius")
                                                                                          .tenant(Tenant.BAZG.name())
                                                                                          .resource("order")
                                                                                          .operation("read")
                                                                                          .build();

    private static final String BP_ID = "BP455";

    private static final String TEMPLATED_URI = "/api/ui/positions/%s/done";

    @Test
    void whenValidPathParameter_thenCallUseCaseAndReturnStatusOK() {
        final UUID positionId = UUID.randomUUID();
        final JeapAuthenticationToken authenticationToken = JeapAuthenticationTestTokenBuilder
                .create()
                .withUserRoles(HALLMARKING_UPDATE_ROLE, ORDER_READ_ROLE)
                .build();

        assertDoesNotThrow(() -> this.mockMvc
                                   .perform(put(TEMPLATED_URI.formatted(positionId))
                                                    .with(authentication(authenticationToken))
                                           )
                                   .andExpect(status().isOk())
                          );
        verify(setPositionHallmarkingDoneUseCase).process(eq(positionId), eq(new AuthorizationInfo(false, List.of(), List.of(Tenant.BAZG))));
    }

    @Test
    void whenAuthenticatedAsBusinessPartner_thenReturnForbidden() {
        final JeapAuthenticationToken authenticationToken = JeapAuthenticationTestTokenBuilder
                .create()
                .withBusinessPartnerRoles(BP_ID, HALLMARKING_UPDATE_ROLE, ORDER_READ_ROLE)
                .build();

        assertDoesNotThrow(() -> this.mockMvc
                                   .perform(put(TEMPLATED_URI.formatted(UUID.randomUUID()))
                                                    .with(authentication(authenticationToken))
                                           )
                                   .andExpect(status().isForbidden())
                          );
        verify(setPositionHallmarkingDoneUseCase, never()).process(any(), any());
    }

    @Test
    void whenAuthenticatedButMissingOrderReadRole_thenReturnForbidden() {
        final JeapAuthenticationToken authenticationToken = JeapAuthenticationTestTokenBuilder
                .create()
                .withUserRoles(HALLMARKING_UPDATE_ROLE)
                .build();

        assertDoesNotThrow(() -> this.mockMvc
                                   .perform(put(TEMPLATED_URI.formatted(UUID.randomUUID()))
                                                    .with(authentication(authenticationToken))
                                           )
                                   .andExpect(status().isForbidden())
                          );
        verify(setPositionHallmarkingDoneUseCase, never()).process(any(), any());
    }
}
