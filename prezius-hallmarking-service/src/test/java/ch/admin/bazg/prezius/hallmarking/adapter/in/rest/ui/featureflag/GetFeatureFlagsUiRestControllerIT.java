package ch.admin.bazg.prezius.hallmarking.adapter.in.rest.ui.featureflag;

import ch.admin.bazg.prezius.hallmarking.testenvironment.ITBase;
import ch.admin.bit.jeap.security.test.resource.JeapAuthenticationTestTokenBuilder;
import ch.admin.bit.jeap.security.test.resource.configuration.JeapOAuth2IntegrationTestResourceConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.togglz.core.manager.FeatureManager;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@Import({JeapOAuth2IntegrationTestResourceConfiguration.class})
class GetFeatureFlagsUiRestControllerIT extends ITBase {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private FeatureManager featureManager;

    @Test
    void get_whenAuthenticated_thenReturnStatusOK() {
        final String url = "/ui-api/features?format=ALL_DISABLED";
        final String expectedResponseBody = """
                {
                    "PREZIUS_3_0": false
                }
                """;
        final var authentication = JeapAuthenticationTestTokenBuilder.create().build();

        assertDoesNotThrow(() -> {
            this.mockMvc.perform(get(url).with(authentication(authentication)))
                        .andExpect(status().isOk())
                        .andExpect(content().json(expectedResponseBody));
        });
    }

}
