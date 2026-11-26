package ch.admin.bazg.prezius.hallmarking.adapter.in.rest.ui.hallmarking.gethallmarkingdetail;

import ch.admin.bazg.prezius.hallmarking.adapter.in.rest.ui.TestFileUtils;
import ch.admin.bazg.prezius.hallmarking.application.ports.in.usecase.GetHallmarkingPositionDetailUseCase;
import ch.admin.bazg.prezius.hallmarking.testenvironment.ITBase;
import ch.admin.bit.jeap.security.resource.semanticAuthentication.SemanticApplicationRole;
import ch.admin.bit.jeap.security.resource.token.JeapAuthenticationToken;
import ch.admin.bit.jeap.security.test.resource.JeapAuthenticationTestTokenBuilder;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
class GetHallmarkingDetailsRestAdapterIT extends ITBase {

    private static final SemanticApplicationRole HALLMARKING_READ_ROLE = SemanticApplicationRole.builder()
                                                                                                .system("prezius")
                                                                                                .resource("hallmarking")
                                                                                                .operation("read")
                                                                                                .build();
    private static final SemanticApplicationRole ORDER_READ_ROLE = SemanticApplicationRole.builder()
                                                                                          .system("prezius")
                                                                                          .resource("order")
                                                                                          .operation("read")
                                                                                          .build();
    private static final String TEMPLATED_URI = "/api/ui/positions/%s";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private GetHallmarkingPositionDetailUseCase getHallmarkingPositionDetailUseCase;

    @MockitoBean
    private GetHallmarkingPositionDetailResponseMapper responseMapper;

    @Test
    void whenValidRequest_thenReturnExpectedResponseAndSuccessStatusOK() throws JacksonException {
        final UUID positionId = UUID.randomUUID();
        final String responseBody = TestFileUtils.readResponseJson("get-hallmarking-position-detail.json");
        final HallmarkingPositionDetailResponseDto expectedResponse = objectMapper.readValue(responseBody, new TypeReference<>() {});

        when(getHallmarkingPositionDetailUseCase.process(eq(positionId), any())).thenReturn(mock());
        when(responseMapper.toResponseDto(any())).thenReturn(expectedResponse);

        final JeapAuthenticationToken authenticationToken = JeapAuthenticationTestTokenBuilder
                .create()
                .withUserRoles(HALLMARKING_READ_ROLE, ORDER_READ_ROLE)
                .build();

        assertDoesNotThrow(() -> this.mockMvc
                                   .perform(get(TEMPLATED_URI.formatted(positionId))
                                                    .with(authentication(authenticationToken)))
                                   .andExpect(status().isOk())
                                   .andExpect(content().json(responseBody))
                          );

        verify(getHallmarkingPositionDetailUseCase).process(eq(positionId), any());
    }

    @Test
    void whenAuthenticatedAsBusinessPartner_thenReturnForbidden() {
        final UUID positionId = UUID.randomUUID();
        final JeapAuthenticationToken authenticationToken = JeapAuthenticationTestTokenBuilder
                .create()
                .withBusinessPartnerRoles("BP_ID", HALLMARKING_READ_ROLE, ORDER_READ_ROLE)
                .build();

        assertDoesNotThrow(() -> this.mockMvc
                                   .perform(get(TEMPLATED_URI.formatted(positionId))
                                                    .with(authentication(authenticationToken)))
                                   .andExpect(status().isForbidden())
                          );
        verify(getHallmarkingPositionDetailUseCase, never()).process(any(), any());
    }

    @Test
    void whenAuthenticatedButMissingCorrectRole_thenReturnForbidden() {
        final UUID positionId = UUID.randomUUID();
        final JeapAuthenticationToken authenticationToken = JeapAuthenticationTestTokenBuilder
                .create()
                .withUserRoles(ORDER_READ_ROLE)
                .build();

        assertDoesNotThrow(() -> this.mockMvc
                                   .perform(get(TEMPLATED_URI.formatted(positionId))
                                                    .with(authentication(authenticationToken)))
                                   .andExpect(status().isForbidden())
                          );
        verify(getHallmarkingPositionDetailUseCase, never()).process(any(), any());
    }
}
