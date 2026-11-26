package ch.admin.bazg.prezius.hallmarking.adapter.in.rest.publicapi.hallmarking;

import ch.admin.bazg.prezius.hallmarking.application.ports.in.query.GetHallmarkingsByOrderBusinessIdQuery;
import ch.admin.bazg.prezius.hallmarking.domain.Hallmarking;
import ch.admin.bazg.prezius.hallmarking.domain.PositionContext;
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

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
class HallmarkingResourceIT extends ITBase {

    private final MockMvc mockMvc;
    private final ObjectMapper objectMapper;

    @MockitoBean
    private GetHallmarkingsByOrderBusinessIdQuery getHallmarkingsByOrderBusinessIdQuery;

    private final String BASE_URL = "/api/public/orders/%s/hallmarkings";
    private final String ORDER_BUSINESS_ID = "orderBusinessId";
    private final UUID POSITION_ID = UUID.randomUUID();
    private final UUID POSITION_ID_2 = UUID.randomUUID();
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
    void getHallmarkingByOrderBusinessId_whenHallmarkingsExistForGivenOrderBusinessId_thenReturnMapWithPositionAsKeyAndListHallmarkingsAsValue() {
        final PositionContext positionContext1 = positionContextGenerator.generate(pc -> pc.positionId(POSITION_ID));
        final PositionContext positionContext2 = positionContextGenerator.generate(pc -> pc.positionId(POSITION_ID_2));
        final Hallmarking hallmarking1 = this.hallmarkingGenerator.generate(hallmarking -> hallmarking.positionContext(positionContext1));
        final Hallmarking hallmarking2 = this.hallmarkingGenerator.generate(hallmarking -> hallmarking.positionContext(positionContext1));
        final Hallmarking hallmarking3 = this.hallmarkingGenerator.generate(hallmarking -> hallmarking.positionContext(positionContext2));

        when(this.getHallmarkingsByOrderBusinessIdQuery.process(ORDER_BUSINESS_ID)).thenReturn(
                List.of(hallmarking1, hallmarking2, hallmarking3));

        final JeapAuthenticationToken jeapAuthenticationToken = JeapAuthenticationTestTokenBuilder.create().withUserRoles(PREZIUS_HALLMARKING_READ_ROLE).build();

        assertDoesNotThrow(() -> {
            final MockHttpServletResponse response = this.mockMvc.perform(get(BASE_URL.formatted(ORDER_BUSINESS_ID))
                                                                                  .with(authentication(jeapAuthenticationToken)))
                                                                 .andExpect(status().isOk())
                                                                 .andReturn().getResponse();

            final Map<UUID, List<HallmarkingPublicDto>> result = objectMapper.readValue(response.getContentAsString(), new TypeReference<Map<UUID, List<HallmarkingPublicDto>>>() {});

            //first group with POSITION_ID as key
            final var hallmarkingDtosOfFirstPosition = result.get(POSITION_ID);
            assertThat(hallmarkingDtosOfFirstPosition).hasSize(2);
            assertThat(hallmarkingDtosOfFirstPosition.getFirst().id()).isEqualTo(hallmarking1.getId());
            assertThat(hallmarkingDtosOfFirstPosition.getFirst().positionId()).isEqualTo(hallmarking1.getPositionContext().getPositionId());
            assertThat(hallmarkingDtosOfFirstPosition.getFirst().orderBusinessId()).isEqualTo(hallmarking1.getPositionContext().getOrderBusinessId());
            assertThat(hallmarkingDtosOfFirstPosition.getFirst().hallmarkingMethod()).isEqualTo(hallmarking1.getHallmarkingMethod());
            assertThat(hallmarkingDtosOfFirstPosition.getFirst().hallmarkingType()).isEqualTo(hallmarking1.getHallmarkingType());
            assertThat(hallmarkingDtosOfFirstPosition.getFirst().hallmarkingToolReference()).isEqualTo(hallmarking1.getHallmarkingToolReference());
            assertThat(hallmarkingDtosOfFirstPosition.getFirst().creationDate()).isEqualTo(hallmarking1.getCreationDate());
            assertThat(hallmarkingDtosOfFirstPosition.getFirst().deletionDate()).isEqualTo(hallmarking1.getDeletionDate());
            assertThat(hallmarkingDtosOfFirstPosition.get(1).id()).isEqualTo(hallmarking2.getId());
            assertThat(hallmarkingDtosOfFirstPosition.get(1).positionId()).isEqualTo(hallmarking2.getPositionContext().getPositionId());
            assertThat(hallmarkingDtosOfFirstPosition.get(1).orderBusinessId()).isEqualTo(hallmarking2.getPositionContext().getOrderBusinessId());
            assertThat(hallmarkingDtosOfFirstPosition.get(1).hallmarkingMethod()).isEqualTo(hallmarking2.getHallmarkingMethod());
            assertThat(hallmarkingDtosOfFirstPosition.get(1).hallmarkingType()).isEqualTo(hallmarking2.getHallmarkingType());
            assertThat(hallmarkingDtosOfFirstPosition.get(1).hallmarkingToolReference()).isEqualTo(hallmarking2.getHallmarkingToolReference());
            assertThat(hallmarkingDtosOfFirstPosition.get(1).creationDate()).isEqualTo(hallmarking2.getCreationDate());
            assertThat(hallmarkingDtosOfFirstPosition.get(1).deletionDate()).isEqualTo(hallmarking2.getDeletionDate());

            //second group with POSITION_ID_2 as key
            final var hallmarkingDtosOfSecondPosition = result.get(POSITION_ID_2);
            assertThat(hallmarkingDtosOfSecondPosition).hasSize(1);
            assertThat(hallmarkingDtosOfSecondPosition.getFirst().id()).isEqualTo(hallmarking3.getId());
            assertThat(hallmarkingDtosOfSecondPosition.getFirst().positionId()).isEqualTo(hallmarking3.getPositionContext().getPositionId());
            assertThat(hallmarkingDtosOfSecondPosition.getFirst().orderBusinessId()).isEqualTo(hallmarking3.getPositionContext().getOrderBusinessId());
            assertThat(hallmarkingDtosOfSecondPosition.getFirst().hallmarkingMethod()).isEqualTo(hallmarking3.getHallmarkingMethod());
            assertThat(hallmarkingDtosOfSecondPosition.getFirst().hallmarkingType()).isEqualTo(hallmarking3.getHallmarkingType());
            assertThat(hallmarkingDtosOfSecondPosition.getFirst().hallmarkingToolReference()).isEqualTo(hallmarking1.getHallmarkingToolReference());
            assertThat(hallmarkingDtosOfSecondPosition.getFirst().creationDate()).isEqualTo(hallmarking3.getCreationDate());
            assertThat(hallmarkingDtosOfSecondPosition.getFirst().deletionDate()).isEqualTo(hallmarking3.getDeletionDate());
        });
    }

    @Test
    void getHallmarkingByOrderBusinessId_whenUserHasAWrongRole_thenReturnForbidden() {
        final JeapAuthenticationToken jeapAuthenticationToken = JeapAuthenticationTestTokenBuilder.create().withUserRoles(PREZIUS_HALLMARKING_READ_WITH_TENANT).build();

        assertDoesNotThrow(() -> {
            this.mockMvc.perform(get(BASE_URL.formatted(ORDER_BUSINESS_ID))
                                         .with(authentication(jeapAuthenticationToken)))
                        .andExpect(status().isForbidden())
                        .andReturn().getResponse();
        });
    }

    @Test
    void getHallmarkingByOrderBusinessId_whenUserIsBP_thenReturnForbidden() {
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
    void getHallmarkingByOrderBusinessId_whenNoHallmarkingExist_thenReturnEmptyMap() {
        when(this.getHallmarkingsByOrderBusinessIdQuery.process(ORDER_BUSINESS_ID)).thenReturn(List.of());

        final JeapAuthenticationToken jeapAuthenticationToken = JeapAuthenticationTestTokenBuilder.create().withUserRoles(PREZIUS_HALLMARKING_READ_ROLE).build();

        assertDoesNotThrow(() -> {
            final MockHttpServletResponse response = this.mockMvc.perform(get(BASE_URL.formatted(ORDER_BUSINESS_ID))
                                                                                  .with(authentication(jeapAuthenticationToken)))
                                                                 .andExpect(status().isOk())
                                                                 .andReturn().getResponse();

            final Map<UUID, List<HallmarkingPublicDto>> result = objectMapper.readValue(response.getContentAsString(), new TypeReference<Map<UUID, List<HallmarkingPublicDto>>>() {});

            assertThat(result)
                    .isInstanceOf(Map.class)
                    .isEmpty();
        });
    }
}
