package ch.admin.bazg.prezius.hallmarking.adapter.in.rest.ui.hallmarking.update;

import ch.admin.bazg.prezius.common.domain.order.Tenant;
import ch.admin.bazg.prezius.hallmarking.adapter.in.rest.ui.TestFileUtils;
import ch.admin.bazg.prezius.hallmarking.application.ports.in.usecase.UpdateHallmarkingUseCase;
import ch.admin.bazg.prezius.hallmarking.domain.Hallmarking;
import ch.admin.bazg.prezius.hallmarking.testenvironment.ITBase;
import ch.admin.bit.jeap.security.resource.semanticAuthentication.SemanticApplicationRole;
import ch.admin.bit.jeap.security.resource.token.JeapAuthenticationToken;
import ch.admin.bit.jeap.security.test.resource.JeapAuthenticationTestTokenBuilder;
import org.apache.commons.lang3.reflect.FieldUtils;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
class UpdateHallmarkingRestAdapterIT extends ITBase {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UpdateHallmarkingUseCase updateHallmarkingUseCase;

    private static final SemanticApplicationRole HALLMARKING_UPDATE_ROLE = SemanticApplicationRole.builder()
                                                                                                  .system("prezius")
                                                                                                  .tenant(Tenant.BAZG.name())
                                                                                                  .resource("hallmarking")
                                                                                                  .operation("update")
                                                                                                  .build();

    private static final SemanticApplicationRole PREZIUS_TEST_ROLE = SemanticApplicationRole.builder()
                                                                                            .system("prezius")
                                                                                            .resource("hallmarking")
                                                                                            .operation("test")
                                                                                            .build();

    private static final String BP_ID = "BP455";

    private static final String TEMPLATED_URI = "/api/ui/hallmarkings/%s";

    @Test
    void whenValidRequestBody_thenReturnExpectedResponseAndSuccessStatusOK() throws IllegalAccessException {
        final String requestBody = TestFileUtils.readRequestJson("update-hallmarking.json");

        final String hallmarkingId = "d0a38069-1e17-4429-b751-77ee66fc06ab";
        final Hallmarking expectedHallmarking = hallmarkingGenerator.generate(builder -> builder
                .positionContext(positionContextGenerator.generate(pc -> pc.positionId(UUID.fromString("7f9d1751-71e5-4aa2-bb08-a1cbbe8bb903"))))
                .hallmarkingType(Hallmarking.HallmarkingType.SINGLE_SWISS)
                .hallmarkingMethod(Hallmarking.HallmarkingMethod.BOTH)
                .hallmarkingToolReference("toolReference"));
        FieldUtils.writeField(expectedHallmarking, "id", UUID.fromString(hallmarkingId), true);
        when(updateHallmarkingUseCase.process(any())).thenReturn(expectedHallmarking);

        final JeapAuthenticationToken authenticationToken = JeapAuthenticationTestTokenBuilder
                .create()
                .withUserRoles(HALLMARKING_UPDATE_ROLE)
                .build();

        assertDoesNotThrow(() -> this.mockMvc
                                   .perform(put(TEMPLATED_URI.formatted(hallmarkingId))
                                                    .with(authentication(authenticationToken))
                                                    .contentType(MediaType.APPLICATION_JSON)
                                                    .content(requestBody))
                                   .andExpect(status().isNoContent())
                          );

        final var argumentCaptor = ArgumentCaptor.forClass(UpdateHallmarkingUseCase.Input.class);
        verify(updateHallmarkingUseCase).process(argumentCaptor.capture());
        assertThat(argumentCaptor.getValue().hallmarkingId()).isEqualTo(expectedHallmarking.getId());
        assertThat(argumentCaptor.getValue().hallmarkingType()).isEqualTo(expectedHallmarking.getHallmarkingType());
        assertThat(argumentCaptor.getValue().hallmarkingMethod()).isEqualTo(Hallmarking.HallmarkingMethod.LASER);
        assertThat(argumentCaptor.getValue().hallmarkingToolReference()).isEqualTo(expectedHallmarking.getHallmarkingToolReference());
    }

    @Test
    void whenAuthenticatedAsBusinessPartner_thenReturnForbidden() {
        final String requestBody = TestFileUtils.readRequestJson("update-hallmarking.json");
        final JeapAuthenticationToken authenticationToken = JeapAuthenticationTestTokenBuilder
                .create()
                .withBusinessPartnerRoles(BP_ID, HALLMARKING_UPDATE_ROLE)
                .build();

        assertDoesNotThrow(() -> this.mockMvc
                                   .perform(put(TEMPLATED_URI.formatted(UUID.randomUUID()))
                                                    .with(authentication(authenticationToken))
                                                    .contentType(MediaType.APPLICATION_JSON)
                                                    .content(requestBody))
                                   .andExpect(status().isForbidden())
                                   .andReturn().getResponse()
                          );
        verify(updateHallmarkingUseCase, never()).process(any());
    }

    @Test
    void whenAuthenticatedButMissingCorrectRole_thenReturnForbidden() {
        final String requestBody = TestFileUtils.readRequestJson("update-hallmarking.json");
        final JeapAuthenticationToken authenticationToken = JeapAuthenticationTestTokenBuilder
                .create()
                .withUserRoles(PREZIUS_TEST_ROLE)
                .build();

        assertDoesNotThrow(() -> this.mockMvc
                                   .perform(put(TEMPLATED_URI.formatted(UUID.randomUUID()))
                                                    .with(authentication(authenticationToken))
                                                    .contentType(MediaType.APPLICATION_JSON)
                                                    .content(requestBody))
                                   .andExpect(status().isForbidden())
                                   .andReturn().getResponse()
                          );
        verify(updateHallmarkingUseCase, never()).process(any());
    }

    @Test
    void whenRequestBodyIsEmpty_thenReturnBadRequest() {
        final JeapAuthenticationToken authenticationToken = JeapAuthenticationTestTokenBuilder
                .create()
                .withUserRoles(HALLMARKING_UPDATE_ROLE)
                .build();

        assertDoesNotThrow(() -> this.mockMvc
                                   .perform(put(TEMPLATED_URI.formatted(UUID.randomUUID()))
                                                    .with(authentication(authenticationToken))
                                                    .contentType(MediaType.APPLICATION_JSON)
                                                    .content(""))
                                   .andExpect(status().isBadRequest())
                                   .andReturn().getResponse()
                          );

        verify(updateHallmarkingUseCase, never()).process(any());
    }

    @Test
    void whenHallmarkingTypeIsNull_thenReturnBadRequest() {
        final String requestDtoString = """
                {
                  "hallmarkingType": "null",
                  "hallmarkingMethod": "LASER",
                  "hallmarkingToolReference": "toolReference"
                }
                            """;

        final JeapAuthenticationToken authenticationToken = JeapAuthenticationTestTokenBuilder
                .create()
                .withUserRoles(HALLMARKING_UPDATE_ROLE)
                .build();

        assertDoesNotThrow(() -> this.mockMvc
                                   .perform(put(TEMPLATED_URI.formatted(UUID.randomUUID()))
                                                    .with(authentication(authenticationToken))
                                                    .contentType(MediaType.APPLICATION_JSON)
                                                    .content(requestDtoString))
                                   .andExpect(status().isBadRequest())
                                   .andReturn().getResponse()
                          );

        verify(updateHallmarkingUseCase, never()).process(any());
    }

    @Test
    void whenHallmarkingMethodIsNull_thenReturnBadRequest() {
        final String requestDtoString = """
                {
                  "hallmarkingType": "SINGLE_SWISS",
                  "hallmarkingMethod": "null",
                  "hallmarkingToolReference": "toolReference"
                }
                            """;

        final JeapAuthenticationToken authenticationToken = JeapAuthenticationTestTokenBuilder
                .create()
                .withUserRoles(HALLMARKING_UPDATE_ROLE)
                .build();

        assertDoesNotThrow(() -> this.mockMvc
                                   .perform(put(TEMPLATED_URI.formatted(UUID.randomUUID()))
                                                    .with(authentication(authenticationToken))
                                                    .contentType(MediaType.APPLICATION_JSON)
                                                    .content(requestDtoString))
                                   .andExpect(status().isBadRequest())
                                   .andReturn().getResponse()
                          );

        verify(updateHallmarkingUseCase, never()).process(any());
    }
}
