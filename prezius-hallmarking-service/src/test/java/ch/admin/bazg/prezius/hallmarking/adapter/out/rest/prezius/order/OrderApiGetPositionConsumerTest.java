package ch.admin.bazg.prezius.hallmarking.adapter.out.rest.prezius.order;

import au.com.dius.pact.consumer.dsl.PactBuilder;
import au.com.dius.pact.consumer.dsl.PactDslJsonBody;
import au.com.dius.pact.consumer.junit5.PactTestFor;
import au.com.dius.pact.core.model.PactSpecVersion;
import au.com.dius.pact.core.model.V4Pact;
import au.com.dius.pact.core.model.annotations.Pact;
import ch.admin.bazg.prezius.common.domain.order.hallmarking.GoodsType;
import ch.admin.bazg.prezius.hallmarking.domain.valueobject.Position;
import ch.admin.bazg.prezius.hallmarking.testenvironment.PactConsumerBaseTest;
import ch.admin.bit.jeap.security.resource.semanticAuthentication.SemanticApplicationRole;
import ch.admin.bit.jeap.security.resource.token.JeapAuthenticationContext;
import ch.admin.bit.jeap.security.test.client.MockJeapOAuth2RestClientBuilderFactory;
import ch.admin.bit.jeap.security.test.jws.JwsBuilderFactory;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@PactTestFor(pactVersion = PactSpecVersion.V4, providerName = "bazg-prezius-order-scs")
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class OrderApiGetPositionConsumerTest extends PactConsumerBaseTest {

    private final OrdersServicePublicRestApiAdapter ordersServicePublicRestApiAdapter;
    private final MockJeapOAuth2RestClientBuilderFactory restClientBuilderFactory;

    private static final String PROVIDER = "bazg-prezius-order-scs";
    private static final String API_PATH_POSITION = "/prezius-order/api/public/hallmarking-positions/%s";
    private final UUID POSITION_ID = UUID.fromString("b2301129-8651-4a82-b3d1-41991e24b0ad");

    private final String ORDER_BUSINESS_ID = "orderId";
    private final UUID ORDER_ID = UUID.fromString("c24b0d48-b159-4c8a-8b18-ede81cee3752");
    private final int BATCH_COUNT = 10;
    private final int NUMBER = 10;
    private final GoodsType GOODS_TYPE = GoodsType.WATCH_CASE;
    private final boolean AG = false;
    private final boolean AU = true;
    private final boolean PD = false;
    private final boolean PT = false;
    private final int PIECE_COUNT = 10;
    private final String TOOL = "CHE 123.456.789";
    private final boolean FORMAL_EXAM_DONE = false;
    private final boolean MATERIAL_EXAM_DONE = false;
    private final boolean VALIDATION_DATE = false;
    private final boolean COMPLAINT_RESOLVED = false;
    private final boolean HALLMARKING_DONE = false;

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
    V4Pact getPositionById(final PactBuilder builder) {
        final String path = API_PATH_POSITION.formatted(POSITION_ID);
        return builder
                .given("A public position with id %s present".formatted(POSITION_ID))
                .expectsToReceiveHttpInteraction("A GET request to " + path, httpInteractionBuilder -> httpInteractionBuilder
                        .withRequest(httpRequestBuilder -> httpRequestBuilder
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + orderReadToken)
                                .method(HttpMethod.GET.name())
                                .path(path))
                        .willRespondWith(httpResponseBuilder -> httpResponseBuilder
                                .status(200)
                                .header("content-type", "application/json")
                                .body(new PactDslJsonBody()
                                        .uuid("id", POSITION_ID.toString())
                                        .stringValue("orderBusinessId", ORDER_BUSINESS_ID)
                                        .uuid("orderId", ORDER_ID.toString())
                                        .numberValue("batchCount", BATCH_COUNT)
                                        .numberValue("pieceCount", 10)
                                        .numberValue("number", NUMBER)
                                        .stringValue("goodsType", GOODS_TYPE.toString())
                                        .booleanValue("ag", AG)
                                        .booleanValue("au", AU)
                                        .booleanValue("pd", PD)
                                        .booleanValue("pt", PT)
                                        .numberValue("pieceCount", PIECE_COUNT)
                                        .stringValue("tool", TOOL)
                                        .booleanType("formalExamDone", false)
                                        .booleanType("materialExamDone", false)
                                        .booleanType("validationDone", false)
                                        .booleanType("complaintResolved", false)
                                        .booleanType("hallmarkingDone", false)
                                        .integerType("notContestedBatchCount")
                                        .integerType("notContestedPieceCount")
                                        .booleanType("certificateRequiredBySystem")
                                        .booleanType("certificateUploaded"))))
                .toPact();
    }

    @Test
    @PactTestFor(pactMethod = "getPositionById")
    void getPositionById_whenCallWithPositionId_thenReceivePosition() {
        restClientBuilderFactory.getAuthTokenProvider().setAuthToken(orderReadToken);

        final Position resultPosition = ordersServicePublicRestApiAdapter.getPositionById(POSITION_ID);

        assertThat(resultPosition.getId()).isEqualTo(POSITION_ID);
        assertThat(resultPosition.getOrderBusinessId()).isEqualTo(ORDER_BUSINESS_ID);
        assertThat(resultPosition.getOrderId()).isEqualTo(ORDER_ID);
        assertThat(resultPosition.getBatchCount()).isEqualTo(BATCH_COUNT);
        assertThat(resultPosition.getNumber()).isEqualTo(NUMBER);
        assertThat(resultPosition.getGoodsType()).isEqualTo(GOODS_TYPE);
        assertThat(resultPosition.isSilver()).isEqualTo(AG);
        assertThat(resultPosition.isGold()).isEqualTo(AU);
        assertThat(resultPosition.isPalladium()).isEqualTo(PD);
        assertThat(resultPosition.isPlatinum()).isEqualTo(PT);
        assertThat(resultPosition.getPieceCount()).isEqualTo(PIECE_COUNT);
        assertThat(resultPosition.getTool()).isEqualTo(TOOL);
        assertThat(resultPosition.isFormalExamDone()).isEqualTo(FORMAL_EXAM_DONE);
        assertThat(resultPosition.isMaterialExamDone()).isEqualTo(MATERIAL_EXAM_DONE);
        assertThat(resultPosition.isValidationDone()).isEqualTo(VALIDATION_DATE);
        assertThat(resultPosition.isComplaintResolved()).isEqualTo(COMPLAINT_RESOLVED);
        assertThat(resultPosition.isHallmarkingDone()).isEqualTo(HALLMARKING_DONE);

    }
}
