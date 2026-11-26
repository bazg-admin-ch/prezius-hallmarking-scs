package ch.admin.bazg.prezius.hallmarking.controller;

import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.common.domain.order.Tenant;
import ch.admin.bazg.prezius.hallmarking.adapter.in.rest.ui.hallmarking.update.SwaggerTestData;
import ch.admin.bazg.prezius.hallmarking.adapter.out.jpa.HallmarkingRepository;
import ch.admin.bazg.prezius.hallmarking.application.ports.out.GetOrdersPort;
import ch.admin.bazg.prezius.hallmarking.application.ports.out.GetPositionsPort;
import ch.admin.bazg.prezius.hallmarking.application.ports.out.message.PublishTransactionalEventsPort;
import ch.admin.bazg.prezius.hallmarking.application.ports.out.persistence.DeletePositionContextPort;
import ch.admin.bazg.prezius.hallmarking.application.ports.out.persistence.GetPositionContextPort;
import ch.admin.bazg.prezius.hallmarking.application.ports.out.persistence.StorePositionContextPort;
import ch.admin.bazg.prezius.hallmarking.domain.PositionContext;
import ch.admin.bazg.prezius.hallmarking.domain.valueobject.Order;
import ch.admin.bazg.prezius.hallmarking.testenvironment.ITBase;
import ch.admin.bit.jeap.security.resource.semanticAuthentication.SemanticApplicationRole;
import ch.admin.bit.jeap.security.resource.token.JeapAuthenticationToken;
import ch.admin.bit.jeap.security.test.resource.JeapAuthenticationTestTokenBuilder;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.RequestBuilder;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
class BpAndTenantAccessControllerIT extends ITBase {
    private static final String AUTHENTICATED_BUSINESS_PARTNER_ID = "1000131417";
    private static final String ORDER_BUSINESS_ID = "12345";
    private static final UUID ORDER_ID = UUID.randomUUID();
    private static final UUID POSITION_ID = UUID.randomUUID();
    private PositionContext positionContext;
    private Order order;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GetPositionsPort getPositionsPort;
    @MockitoBean
    private GetOrdersPort getOrdersPort;
    @MockitoBean
    private GetPositionContextPort getPositionContextPort;
    @MockitoBean
    private DeletePositionContextPort deletePositionContextPort;
    @MockitoBean
    private StorePositionContextPort storePositionContextPort;
    @MockitoBean
    private PublishTransactionalEventsPort publishTransactionalEventsPort;
    @MockitoBean
    private HallmarkingRepository hallmarkingRepository;

    @ParameterizedTest(name = "BAZG user is not authorized to call {0}")
    @MethodSource("provideArgumentsAsBazgTenant")
    void whenBazgUserWantsToAccessNeOrder_thenReturnForbidden(
            final String ignore,
            final RequestBuilder requestBuilder) {
        this.positionContext = createPositionContext(ControlOffice.CDFC);
        this.order = orderGenerator.generate(o -> o.setId(ORDER_BUSINESS_ID));
        this.mockFindByIdMethods();

        this.executeHttpCallAndExpectForbidden(requestBuilder);
    }

    @ParameterizedTest(name = "BAZG user is authorized to call {0}")
    @MethodSource("provideArgumentsAsBazgTenant")
    void whenBazgUserWantsToAccessBazgOrder_thenDoNotReturnForbidden(
            final String ignore,
            final RequestBuilder requestBuilder) {
        this.positionContext = createPositionContext(ControlOffice.BASC);
        this.mockFindByIdMethods();

        this.executeHttpCallAllowed(requestBuilder);
    }

    @ParameterizedTest(name = "NE user is not authorized to call {0}")
    @MethodSource("provideArgumentsAsNeTenant")
    void whenNeUserWantsToAccessBazgOrder_thenReturnForbidden(
            final String ignore,
            final RequestBuilder requestBuilder) {
        this.positionContext = createPositionContext(ControlOffice.BIEC);
        this.order = orderGenerator.generate(o -> o.setId(ORDER_BUSINESS_ID));
        this.mockFindByIdMethods();

        this.executeHttpCallAndExpectForbidden(requestBuilder);
    }

    @ParameterizedTest(name = "BP is authorized to call {0}")
    @MethodSource("provideArgumentsAsNeTenant")
    void whenNeUserWantsToAccessNeOrder_thenDoNotReturnForbidden(
            final String ignore,
            final RequestBuilder requestBuilder) {
        this.positionContext = createPositionContext(ControlOffice.CDFC);
        this.mockFindByIdMethods();

        this.executeHttpCallAllowed(requestBuilder);
    }

    @ParameterizedTest(name = "BP is authorized to call {0}")
    @MethodSource("provideArgumentsAuthorizedToAccessAll")
    void whenDevOpsUserWantsToAccessNeOrder_thenDoNotReturnForbidden(
            final String ignore,
            final RequestBuilder requestBuilder) {
        this.positionContext = createPositionContext(ControlOffice.CDFC);
        this.mockFindByIdMethods();

        this.executeHttpCallAllowed(requestBuilder);
    }

    @ParameterizedTest(name = "BP is authorized to call {0}")
    @MethodSource("provideArgumentsAuthorizedToAccessAll")
    void whenDevOpsUserWantsToAccessBazgOrder_thenDoNotReturnForbidden(
            final String ignore,
            final RequestBuilder requestBuilder) {
        this.positionContext = createPositionContext(ControlOffice.BIEC);
        this.mockFindByIdMethods();

        this.executeHttpCallAllowed(requestBuilder);
    }

    @ParameterizedTest(name = "BP is not authorized to call {0}")
    @MethodSource("provideArgumentsAsBusinessPartner")
    void whenBusinessPartnerWantsToAccessOrder_thenReturnForbidden(
            final String ignore,
            final RequestBuilder requestBuilder) {
        this.positionContext = createPositionContext(ControlOffice.BASC);
        this.mockFindByIdMethods();

        this.executeHttpCallAndExpectForbidden(requestBuilder);
    }

    private static Stream<Arguments> provideArgumentsAsBazgTenant() {
        return provideArgumentsWithAuthorizationToken(createAuthenticationAsTenant(Tenant.BAZG));
    }

    private static Stream<Arguments> provideArgumentsAsNeTenant() {
        return provideArgumentsWithAuthorizationToken(createAuthenticationAsTenant(Tenant.NE));
    }

    private static Stream<Arguments> provideArgumentsAuthorizedToAccessAll() {
        return provideArgumentsWithAuthorizationToken(createAuthenticationAsTenant(null));
    }

    private static Stream<Arguments> provideArgumentsAsBusinessPartner() {
        return provideArgumentsWithAuthorizationToken(createAuthenticationAsBusinessPartner());
    }

    private static Stream<Arguments> provideArgumentsWithAuthorizationToken(final JeapAuthenticationToken authenticationToken) {
        final UUID hallmarkingId = UUID.randomUUID();
        return Stream.of(
                Arguments.of("getHallmarkingPositionsForOrder", get("/api/ui/positions")
                        .param("orderId", ORDER_ID.toString())
                        .with(authentication(authenticationToken))),
                Arguments.of("setPositionHallmarkingDone", put("/api/ui/positions/{positionId}/done", POSITION_ID)
                        .with(authentication(authenticationToken))),
                Arguments.of("updateHallmarking", put("/api/ui/hallmarkings/{hallmarkingId}", hallmarkingId)
                                     .with(authentication(authenticationToken))
                                     .content(SwaggerTestData.UPDATE_HALLMARKING_REQUEST_DTO)
                                     .contentType(MediaType.APPLICATION_JSON_VALUE)),
                Arguments.of("deleteHallmarking", delete("/api/ui/hallmarkings/{hallmarkingId}", hallmarkingId)
                                     .with(authentication(authenticationToken)))
                        );
    }

    private static JeapAuthenticationToken createAuthenticationAsTenant(final Tenant tenant) {
        return JeapAuthenticationTestTokenBuilder.create()
                                                 .withUserRoles(getOrderRoles(tenant))
                                                 .build();
    }

    private static JeapAuthenticationToken createAuthenticationAsBusinessPartner() {
        return JeapAuthenticationTestTokenBuilder
                .create()
                .withBusinessPartnerRoles(AUTHENTICATED_BUSINESS_PARTNER_ID, getOrderRoles(null))
                .build();
    }

    private static List<SemanticApplicationRole> getOrderRoles(final Tenant tenant) {
        final String tenantName = Optional.ofNullable(tenant)
                                          .map(Tenant::name)
                                          .orElse(null);
        final var roleBuilders = List.of(
                SemanticApplicationRole.builder()
                                       .system("prezius")
                                       .resource("order")
                                       .operation("read"),
                SemanticApplicationRole.builder()
                                       .system("prezius")
                                       .resource("order")
                                       .operation("create"),
                SemanticApplicationRole.builder()
                                       .system("prezius")
                                       .resource("order")
                                       .operation("update"),
                SemanticApplicationRole.builder()
                                       .system("prezius")
                                       .resource("order")
                                       .operation("delete"),
                SemanticApplicationRole.builder()
                                       .system("prezius")
                                       .resource("hallmarking")
                                       .operation("read"),
                SemanticApplicationRole.builder()
                                       .system("prezius")
                                       .resource("hallmarking")
                                       .operation("create"),
                SemanticApplicationRole.builder()
                                       .system("prezius")
                                       .resource("hallmarking")
                                       .operation("update"),
                SemanticApplicationRole.builder()
                                       .system("prezius")
                                       .resource("hallmarking")
                                       .operation("delete")
                                        );

        return roleBuilders.stream()
                           .map(builder -> builder.tenant(tenantName))
                           .map(SemanticApplicationRole.SemanticApplicationRoleBuilder::build)
                           .toList();
    }

    private PositionContext createPositionContext(final ControlOffice controlOffice) {
        return positionContextGenerator.generate(pc -> pc
                .positionId(POSITION_ID)
                .orderBusinessId(ORDER_BUSINESS_ID)
                .orderId(ORDER_ID)
                .controlOffice(controlOffice)
        );
    }

    private void mockFindByIdMethods() {
        when(this.getPositionsPort.getPositionById(any())).thenReturn(mock());
        when(this.getOrdersPort.getOrderById(any())).thenReturn(order);

        when(this.getPositionContextPort.findByPositionId(any())).thenReturn(Optional.of(positionContext));
        when(this.getPositionContextPort.findControlOfficeByOrderBusinessId(any())).thenReturn(Optional.of(positionContext.getControlOffice()));
        doNothing().when(this.publishTransactionalEventsPort).sendPositionHallmarkingDoneEvent(any());

        final var hallmarking = hallmarkingGenerator.generate(h -> h.positionContext(this.positionContext));
        when(this.hallmarkingRepository.findById(any())).thenReturn(Optional.of(hallmarking));
    }

    private void executeHttpCallAndExpectForbidden(final RequestBuilder requestBuilder) {
        assertDoesNotThrow(() -> this.mockMvc.perform(requestBuilder)
                                             .andExpect(status().isForbidden())
                                             .andReturn().getResponse()
                          );
    }

    private void executeHttpCallAllowed(final RequestBuilder requestBuilder) {
        assertDoesNotThrow(() -> this.mockMvc.perform(requestBuilder)
                                             .andDo(result ->
                                                            assertThat(result.getResponse().getStatus())
                                                                    .isNotEqualTo(400)
                                                                    .isNotEqualTo(403)
                                                   )
                                             .andReturn().getResponse()
                          );
    }
}

