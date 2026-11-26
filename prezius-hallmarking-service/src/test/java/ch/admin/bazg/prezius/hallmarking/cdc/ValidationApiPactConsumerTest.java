package ch.admin.bazg.prezius.hallmarking.cdc;

import au.com.dius.pact.consumer.dsl.PactBuilder;
import au.com.dius.pact.consumer.junit.MockServerConfig;
import au.com.dius.pact.consumer.junit5.PactConsumerTest;
import au.com.dius.pact.consumer.junit5.PactTestFor;
import au.com.dius.pact.core.model.PactSpecVersion;
import au.com.dius.pact.core.model.V4Pact;
import au.com.dius.pact.core.model.annotations.Pact;
import ch.admin.bazg.prezius.hallmarking.application.ports.out.external.GetComplaintsPort;
import ch.admin.bazg.prezius.hallmarking.domain.valueobject.Complaint;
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

import java.util.List;
import java.util.UUID;

import static au.com.dius.pact.consumer.dsl.LambdaDsl.newJsonBody;
import static ch.admin.bazg.prezius.hallmarking.testenvironment.mocks.MockProfiles.MOCK_JOB_SCHEDULERS;
import static ch.admin.bazg.prezius.hallmarking.testenvironment.mocks.MockProfiles.MOCK_MESSAGESENDER;
import static ch.admin.bazg.prezius.hallmarking.testenvironment.mocks.MockProfiles.TEST;
import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles({TEST, MOCK_MESSAGESENDER, MOCK_JOB_SCHEDULERS})
@SpringBootTest
@PactConsumerTest
@PactTestFor(pactVersion = PactSpecVersion.V4, providerName = "bazg-prezius-validation-scs")
@MockServerConfig(hostInterface = "localhost", port = "8889")
@Import(JeapOAuth2IntegrationTestClientConfiguration.class)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
class ValidationApiPactConsumerTest {

    private final MockJeapOAuth2RestClientBuilderFactory restClientBuilderFactory;
    private final GetComplaintsPort getComplaintsPort;

    private static final String CONSUMER = "bazg-prezius-hallmarking-scs";
    private static final String PROVIDER = "bazg-prezius-validation-scs";
    private String complaintReadToken;

    //Values
    private static final UUID POSITION_UUID = UUID.fromString("f73a4b96-e131-4762-9e4b-1184dd8dfb14");
    private static final UUID ORDER_ID = UUID.fromString("45e23c27-3b64-4baa-8b5b-00273adf45c4");


    @BeforeEach
    void init(@Autowired final JwsBuilderFactory jwsBuilderFactory) {
        final var semanticApplicationRole = SemanticApplicationRole.builder()
                                                                   .system("prezius")
                                                                   .resource("complaint")
                                                                   .operation("read")
                                                                   .build();

        complaintReadToken = jwsBuilderFactory.createValidForFixedLongPeriodBuilder("prezius-hallmarking-scs", JeapAuthenticationContext.SYS)
                                              .withUserRoles(semanticApplicationRole)
                                              .build().serialize();
    }

    @Pact(provider = PROVIDER, consumer = CONSUMER)
    private V4Pact getComplaintsByOrderId(final PactBuilder builder) {
        final String path = "/prezius-validation/api/public/orders/v2/%s/complaints".formatted(ORDER_ID);
        return builder
                .given("A complaint with all exams and validations in status CONFORM and positionId f73a4b96-e131-4762-9e4b-1184dd8dfb14 exists for order with id orderBusinessId")
                .expectsToReceiveHttpInteraction("A GET request to " + path, httpInteractionBuilder -> httpInteractionBuilder
                                                         .withRequest(httpRequestBuilder -> httpRequestBuilder
                                                                 .header(HttpHeaders.AUTHORIZATION, "Bearer " + complaintReadToken)
                                                                 .method(HttpMethod.GET.name())
                                                                 .path(path))
                                                         .willRespondWith(httpResponseBuilder -> httpResponseBuilder
                                                                                  .status(200)
                                                                                  .header("content-type", "application/json")
                                                                                  .body(
                                                                                          newJsonBody(obj -> obj
                                                                                                              .object(POSITION_UUID.toString(), complaint -> complaint
                                                                                                                      .uuid("complaintId")
                                                                                                                      .uuid("positionId", POSITION_UUID)
                                                                                                                      .booleanType("immediateCompliance")
                                                                                                                      .nullValue("contestedBatchCount")
                                                                                                                      .nullValue("contestedPieceCount")
                                                                                                                     )
                                                                                                     ).build()
                                                                                       )
                                                                         )
                                                )
                .toPact();
    }

    @Test
    @PactTestFor(pactMethod = "getComplaintsByOrderId")
    void getComplaintsByOrderId_whenCallWithOrderBusinessId_thenReceiveComplaintsDto() {
        restClientBuilderFactory.getAuthTokenProvider().setAuthToken(complaintReadToken);

        final List<Complaint> complaints = getComplaintsPort.getAllByOrderId(ORDER_ID);
        assertThat(complaints).satisfiesExactly(complaint -> {
            assertThat(complaint.positionId()).isEqualTo(POSITION_UUID);
            assertThat(complaint.immediateCompliance()).isTrue();
            assertThat(complaint.complaintId()).isNotNull();
        });
    }
}
