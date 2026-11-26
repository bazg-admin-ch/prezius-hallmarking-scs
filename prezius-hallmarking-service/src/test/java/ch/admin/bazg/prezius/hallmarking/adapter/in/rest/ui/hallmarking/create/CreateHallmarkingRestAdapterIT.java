package ch.admin.bazg.prezius.hallmarking.adapter.in.rest.ui.hallmarking.create;

import ch.admin.bazg.prezius.hallmarking.application.ports.in.usecase.CreateHallmarkingUseCase;
import ch.admin.bazg.prezius.hallmarking.generator.dto.HallmarkingGenerator;
import ch.admin.bazg.prezius.hallmarking.testenvironment.ITBase;
import ch.admin.bit.jeap.security.resource.semanticAuthentication.SemanticApplicationRole;
import ch.admin.bit.jeap.security.resource.token.JeapAuthenticationToken;
import ch.admin.bit.jeap.security.test.resource.JeapAuthenticationTestTokenBuilder;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
class CreateHallmarkingRestAdapterIT extends ITBase {

    private static final SemanticApplicationRole HALLMARKING_UPDATE_ROLE = SemanticApplicationRole.builder()
            .system("prezius")
            .resource("hallmarking")
            .operation("update")
            .build();
    private static final SemanticApplicationRole HALLMARKING_CREATE_ROLE = SemanticApplicationRole.builder()
            .system("prezius")
            .resource("hallmarking")
            .operation("create")
            .build();

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CreateHallmarkingUseCase createHallmarkingUseCase;

    private final HallmarkingGenerator hallmarkingGenerator = new HallmarkingGenerator();

    @Test
    void whenEverythingInsideTheBodyIsOk_thenReturnStatusOk() {
        final String url = "/api/ui/hallmarkings";
        final String requestBody = """
                {
                  "positionId": "218f11ca-e7ec-456c-94d4-f87249bf6f9f",
                  "orderBusinessId": "2344-3455",
                  "hallmarkingType": "DOUBLE",
                  "hallmarkingMethod": "MECHANICAL",
                  "hallmarkingToolReference": "12345678901234567890"
                }
                """;
        final JeapAuthenticationToken authentication = createAuthenticationForUserRoles(HALLMARKING_CREATE_ROLE);
        final var hallmarkingResponse = hallmarkingGenerator.generate(h ->
                h.positionContext(positionContextGenerator.generate(pc -> pc.positionId(UUID.fromString("218f11ca-e7ec-456c-94d4-f87249bf6f9f"))))
        );
        when(createHallmarkingUseCase.process(any())).thenReturn(hallmarkingResponse);

        assertDoesNotThrow(() -> {
            this.mockMvc.perform(post(url)
                            .content(requestBody)
                            .contentType(MediaType.APPLICATION_JSON_VALUE)
                            .with(authentication(authentication)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id", is(hallmarkingResponse.getId().toString())))
                    .andExpect(jsonPath("$.hallmarkingType", is(hallmarkingResponse.getHallmarkingType().name())))
                    .andExpect(jsonPath("$.hallmarkingMethod", is(hallmarkingResponse.getHallmarkingMethod().name())))
                    .andExpect(jsonPath("$.hallmarkingToolReference", is(hallmarkingResponse.getHallmarkingToolReference())))
                    .andExpect(jsonPath("$.positionId", is("218f11ca-e7ec-456c-94d4-f87249bf6f9f")))
                    .andReturn().getResponse();
        });

        final var argumentCaptor = ArgumentCaptor.forClass(CreateHallmarkingUseCase.Input.class);
        verify(createHallmarkingUseCase).process(argumentCaptor.capture());
        assertThat(argumentCaptor.getValue().positionId()).isEqualTo(UUID.fromString("218f11ca-e7ec-456c-94d4-f87249bf6f9f"));
        assertThat(argumentCaptor.getValue().hallmarkingMethod().name()).isEqualTo("MECHANICAL");
        assertThat(argumentCaptor.getValue().hallmarkingType().name()).isEqualTo("DOUBLE");
        assertThat(argumentCaptor.getValue().hallmarkingToolReference()).isEqualTo("12345678901234567890");
        assertThat(argumentCaptor.getValue().authorizationInfo().canAccessAll()).isTrue();
        assertThat(argumentCaptor.getValue().authorizationInfo().allowedTenants()).isEmpty();
        assertThat(argumentCaptor.getValue().authorizationInfo().allowedBusinessPartners()).isEmpty();
    }

    @Test
    void whenToolReferenceLengthExceeded_thenReturnBadRequest() {
        final String url = "/api/ui/hallmarkings";

        final String requestBody = """
                {
                  "positionId": "218f11ca-e7ec-456c-94d4-f87249bf6f9f",
                  "orderBusinessId": "2344-3455",
                  "hallmarkingType": "DOUBLE",
                  "hallmarkingMethod": "MECHANICAL",
                  "hallmarkingToolReference": "123456789012345678901"
                }
                """;
        final JeapAuthenticationToken authentication = createAuthenticationForUserRoles(HALLMARKING_CREATE_ROLE);

        assertDoesNotThrow(() -> {
            this.mockMvc.perform(post(url)
                            .content(requestBody)
                            .contentType(MediaType.APPLICATION_JSON_VALUE)
                            .with(authentication(authentication)))
                    .andExpect(status().isBadRequest())
                    .andReturn().getResponse();
        });
    }

    @Test
    void whenUserHasWrongUserRole_thenReturnForbidden() {
        final String url = "/api/ui/hallmarkings";

        final String requestBody = """
                {
                  "positionId": "218f11ca-e7ec-456c-94d4-f87249bf6f9f",
                  "orderBusinessId": "2344-3455",
                  "hallmarkingType": "DOUBLE",
                  "hallmarkingMethod": "MECHANICAL",
                  "hallmarkingToolReference": "1234567890"
                }
                """;
        final JeapAuthenticationToken authentication = createAuthenticationForUserRoles(HALLMARKING_UPDATE_ROLE);

        assertDoesNotThrow(() -> {
            this.mockMvc.perform(post(url)
                            .content(requestBody)
                            .contentType(MediaType.APPLICATION_JSON_VALUE)
                            .with(authentication(authentication)))
                    .andExpect(status().isForbidden())
                    .andReturn().getResponse();
        });
    }

    @Test
    void whenUserIsBp_thenReturnForbidden() {
        final String url = "/api/ui/hallmarkings";

        final String requestBody = """
                {
                  "positionId": "218f11ca-e7ec-456c-94d4-f87249bf6f9f",
                  "orderBusinessId": "2344-3455",
                  "hallmarkingType": "DOUBLE",
                  "hallmarkingMethod": "MECHANICAL",
                  "hallmarkingToolReference": "1234567890"
                }
                """;
        final JeapAuthenticationToken authentication = createAuthenticationForBpRoles(HALLMARKING_CREATE_ROLE);

        assertDoesNotThrow(() -> {
            this.mockMvc.perform(post(url)
                            .content(requestBody)
                            .contentType(MediaType.APPLICATION_JSON_VALUE)
                            .with(authentication(authentication)))
                    .andExpect(status().isForbidden())
                    .andReturn().getResponse();
        });
    }

    private JeapAuthenticationToken createAuthenticationForUserRoles(final SemanticApplicationRole... userroles) {
        return JeapAuthenticationTestTokenBuilder.create().withUserRoles(userroles).build();
    }

    private JeapAuthenticationToken createAuthenticationForBpRoles(final SemanticApplicationRole... userroles) {
        return JeapAuthenticationTestTokenBuilder.create().withBusinessPartnerRoles("123", userroles).build();
    }

}
