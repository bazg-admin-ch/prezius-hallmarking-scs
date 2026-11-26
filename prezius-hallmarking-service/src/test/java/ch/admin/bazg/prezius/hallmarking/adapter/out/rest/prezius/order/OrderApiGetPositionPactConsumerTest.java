package ch.admin.bazg.prezius.hallmarking.adapter.out.rest.prezius.order;

import au.com.dius.pact.consumer.dsl.PactBuilder;
import au.com.dius.pact.consumer.dsl.PactDslJsonBody;
import au.com.dius.pact.consumer.junit.MockServerConfig;
import au.com.dius.pact.consumer.junit5.PactConsumerTest;
import au.com.dius.pact.consumer.junit5.PactTestFor;
import au.com.dius.pact.core.model.PactSpecVersion;
import au.com.dius.pact.core.model.V4Pact;
import au.com.dius.pact.core.model.annotations.Pact;
import ch.admin.bazg.prezius.common.domain.order.hallmarking.GoodsType;
import ch.admin.bazg.prezius.hallmarking.domain.valueobject.Position;
import ch.admin.bit.jeap.security.resource.semanticAuthentication.SemanticApplicationRole;
import ch.admin.bit.jeap.security.resource.token.JeapAuthenticationContext;
import ch.admin.bit.jeap.security.test.client.MockJeapOAuth2RestClientBuilderFactory;
import ch.admin.bit.jeap.security.test.client.configuration.JeapOAuth2IntegrationTestClientConfiguration;
import ch.admin.bit.jeap.security.test.jws.JwsBuilderFactory;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.test.context.ActiveProfiles;

import java.util.UUID;

import static ch.admin.bazg.prezius.hallmarking.testenvironment.mocks.MockProfiles.MOCK_JOB_SCHEDULERS;
import static ch.admin.bazg.prezius.hallmarking.testenvironment.mocks.MockProfiles.MOCK_MESSAGESENDER;
import static ch.admin.bazg.prezius.hallmarking.testenvironment.mocks.MockProfiles.TEST;
import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles({TEST, MOCK_MESSAGESENDER, MOCK_JOB_SCHEDULERS})
@SpringBootTest
@PactConsumerTest
@PactTestFor(pactVersion = PactSpecVersion.V4, providerName = "bazg-prezius-order-scs")
@MockServerConfig(hostInterface = "localhost", port = "8888")
@Import(JeapOAuth2IntegrationTestClientConfiguration.class)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
class OrderApiGetPositionPactConsumerTest {

    private final OrdersServicePublicRestApiAdapter ordersServicePublicRestApiAdapter;
    private final MockJeapOAuth2RestClientBuilderFactory restClientBuilderFactory;

    private static final String CONSUMER = "bazg-prezius-hallmarking-scs";
    private static final String PROVIDER = "bazg-prezius-order-scs";
    private String orderReadToken;


    @BeforeEach
    void init(@Autowired final JwsBuilderFactory jwsBuilderFactory) {
        final var semanticApplicationRole = SemanticApplicationRole.builder()
                                                                   .system("prezius")
                                                                   .resource("order")
                                                                   .operation("read")
                                                                   .build();

        orderReadToken = jwsBuilderFactory.createValidForFixedLongPeriodBuilder("prezius-hallmarking-scs", JeapAuthenticationContext.SYS)
                                          .withUserRoles(semanticApplicationRole)
                                          .build().serialize();
    }


    @Pact(provider = PROVIDER, consumer = CONSUMER)
    private V4Pact getPositionById(final PactBuilder builder) {
        final String path = "/prezius-order/api/public/hallmarking-positions/%s".formatted("b2301129-8651-4a82-b3d1-41991e24b0ad");
        return builder
                .given("A public position with id b2301129-8651-4a82-b3d1-41991e24b0ad present")
                .expectsToReceiveHttpInteraction("A GET request to " + path, httpInteractionBuilder -> httpInteractionBuilder
                                                         .withRequest(httpRequestBuilder -> httpRequestBuilder
                                                                 .header(HttpHeaders.AUTHORIZATION, "Bearer " + orderReadToken)
                                                                 .method(HttpMethod.GET.name())
                                                                 .path(path))
                                                         .willRespondWith(httpResponseBuilder -> httpResponseBuilder
                                                                 .status(200)
                                                                 .header("content-type", "application/json")
                                                                 .body(new PactDslJsonBody()
                                                                               .uuid("id", "b2301129-8651-4a82-b3d1-41991e24b0ad")
                                                                               .uuid("orderId", "c24b0d48-b159-4c8a-8b18-ede81cee3752")
                                                                               .stringType("orderBusinessId", "240802-PMHM-08-327834")
                                                                               .numberValue("batchCount", 10)
                                                                               .numberValue("pieceCount", 10)
                                                                               .numberValue("number", 10)
                                                                               .stringValue("goodsType", "WATCH_CASE")
                                                                               .booleanValue("ag", false)
                                                                               .booleanValue("au", true)
                                                                               .booleanValue("pt", false)
                                                                               .booleanValue("pd", false)
                                                                               .booleanType("formalExamDone")
                                                                               .booleanType("materialExamDone")
                                                                               .booleanType("validationDone")
                                                                               .booleanType("complaintResolved")
                                                                               .booleanType("hallmarkingDone")
                                                                               .integerType("notContestedBatchCount")
                                                                               .integerType("notContestedPieceCount")
                                                                               .booleanType("certificateRequiredBySystem")
                                                                               .booleanType("certificateUploaded")))
                                                )
                .toPact();
    }

    @Test
    @PactTestFor(pactMethod = "getPositionById")
    void getPositionById_whenCallWithPositionId_thenReceivePositionDto() {
        restClientBuilderFactory.getAuthTokenProvider().setAuthToken(orderReadToken);

        final Position position = ordersServicePublicRestApiAdapter.getPositionById(UUID.fromString("b2301129-8651-4a82-b3d1-41991e24b0ad"));

        assertThat(position.getId()).isEqualTo(UUID.fromString("b2301129-8651-4a82-b3d1-41991e24b0ad"));
        assertThat(position.getOrderId()).isEqualTo(UUID.fromString("c24b0d48-b159-4c8a-8b18-ede81cee3752"));
        assertThat(position.getOrderBusinessId()).isEqualTo("240802-PMHM-08-327834");
        assertThat(position.getGoodsType()).isEqualTo(GoodsType.WATCH_CASE);
    }
}
