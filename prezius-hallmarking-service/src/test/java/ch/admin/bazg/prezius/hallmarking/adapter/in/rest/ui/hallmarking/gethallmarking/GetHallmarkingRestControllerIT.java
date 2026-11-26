package ch.admin.bazg.prezius.hallmarking.adapter.in.rest.ui.hallmarking.gethallmarking;

import ch.admin.bazg.prezius.common.domain.order.Tenant;
import ch.admin.bazg.prezius.hallmarking.adapter.in.rest.ui.TestFileUtils;
import ch.admin.bazg.prezius.hallmarking.application.ports.in.query.GetHallmarkingQuery;
import ch.admin.bazg.prezius.hallmarking.domain.Hallmarking;
import ch.admin.bazg.prezius.hallmarking.testenvironment.ITBase;
import ch.admin.bit.jeap.security.resource.semanticAuthentication.SemanticApplicationRole;
import ch.admin.bit.jeap.security.resource.token.JeapAuthenticationToken;
import ch.admin.bit.jeap.security.test.resource.JeapAuthenticationTestTokenBuilder;
import org.apache.commons.lang3.reflect.FieldUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
class GetHallmarkingRestControllerIT extends ITBase {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GetHallmarkingQuery getHallmarkingQuery;
    static final SemanticApplicationRole HALLMARKING_READ_ROLE = SemanticApplicationRole.builder()
                                                                                          .system("prezius")
                                                                                          .tenant(Tenant.BAZG.name())
                                                                                          .resource("hallmarking")
                                                                                          .operation("read")
                                                                                          .build();

    private static final String BP_ID = "BP455";

    private static final String TEMPLATED_URI = "/api/ui/hallmarkings/%s";

    @Test
    void whenValidRequestBody_thenReturnExpectedResponseAndSuccessStatusOK() throws IllegalAccessException {
        final String responseBody = TestFileUtils.readResponseJson("get-hallmarking.json");

        final UUID hallmarkingId = UUID.fromString("d0a38069-1e17-4429-b751-77ee66fc06ab");
        final Hallmarking expectedHallmarking = hallmarkingGenerator.generate(builder -> builder
                .positionContext(positionContextGenerator.generate(pc -> pc.positionId(UUID.fromString("7f9d1751-71e5-4aa2-bb08-a1cbbe8bb903"))))
                .hallmarkingType(Hallmarking.HallmarkingType.SINGLE_SWISS)
                .hallmarkingMethod(Hallmarking.HallmarkingMethod.BOTH)
                .hallmarkingToolReference("toolReference"));
        FieldUtils.writeField(expectedHallmarking, "id", hallmarkingId, true);
        when(getHallmarkingQuery.getByHallmarkingId(hallmarkingId)).thenReturn(expectedHallmarking);

        final JeapAuthenticationToken authenticationToken = JeapAuthenticationTestTokenBuilder
                .create()
                .withUserRoles(HALLMARKING_READ_ROLE)
                .build();

        assertDoesNotThrow(() -> this.mockMvc
                                   .perform(get(TEMPLATED_URI.formatted(hallmarkingId))
                                                    .with(authentication(authenticationToken))
                                                    .contentType(MediaType.APPLICATION_JSON))
                                   .andExpect(status().isOk())
                                   .andExpect(content().json(responseBody))
                          );

        verify(getHallmarkingQuery).getByHallmarkingId(hallmarkingId);
    }

    @Test
    void whenAuthenticatedAsBusinessPartner_thenReturnForbidden() {
        final String requestBody = TestFileUtils.readRequestJson("update-hallmarking.json");
        final JeapAuthenticationToken authenticationToken = JeapAuthenticationTestTokenBuilder
                .create()
                .withBusinessPartnerRoles(BP_ID, HALLMARKING_READ_ROLE)
                .build();

        assertDoesNotThrow(() -> this.mockMvc
                                   .perform(get(TEMPLATED_URI.formatted(UUID.randomUUID()))
                                                    .with(authentication(authenticationToken))
                                                    .contentType(MediaType.APPLICATION_JSON)
                                                    .content(requestBody))
                                   .andExpect(status().isForbidden())
                                   .andReturn().getResponse()
                          );
        verify(getHallmarkingQuery, never()).getByHallmarkingId(any());
    }



}
