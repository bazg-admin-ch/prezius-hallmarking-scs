package ch.admin.bazg.prezius.hallmarking.cdc;

import au.com.dius.pact.provider.junit5.HttpTestTarget;
import au.com.dius.pact.provider.junit5.PactVerificationContext;
import au.com.dius.pact.provider.junit5.PactVerificationInvocationContextProvider;
import au.com.dius.pact.provider.junitsupport.AllowOverridePactUrl;
import au.com.dius.pact.provider.junitsupport.IgnoreNoPactsToVerify;
import au.com.dius.pact.provider.junitsupport.Provider;
import au.com.dius.pact.provider.junitsupport.State;
import au.com.dius.pact.provider.junitsupport.loader.PactBroker;
import ch.admin.bazg.prezius.common.audit.AuditMetadata;
import ch.admin.bazg.prezius.common.audit.UserAuditMetadata;
import ch.admin.bazg.prezius.hallmarking.application.ports.in.query.GetLastModifiedHallmarkingQuery;
import ch.admin.bazg.prezius.hallmarking.application.ports.in.usecase.GetPositionHallmarkingUseCase;
import ch.admin.bazg.prezius.hallmarking.application.ports.out.GetOrdersPort;
import ch.admin.bazg.prezius.hallmarking.application.ports.out.GetPositionsPort;
import ch.admin.bazg.prezius.hallmarking.application.ports.out.external.GetComplaintsPort;
import ch.admin.bazg.prezius.hallmarking.domain.Hallmarking;
import ch.admin.bazg.prezius.hallmarking.domain.StorageHelper;
import ch.admin.bazg.prezius.hallmarking.domain.valueobject.Position;
import ch.admin.bazg.prezius.hallmarking.generator.PositionContextGenerator;
import ch.admin.bazg.prezius.hallmarking.generator.dto.HallmarkingGenerator;
import ch.admin.bit.jeap.security.test.jws.JwsBuilder;
import ch.admin.bit.jeap.security.test.resource.configuration.JeapOAuth2IntegrationTestResourceConfiguration;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestTemplate;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestExecutionListeners;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.jdbc.Sql;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static ch.admin.bazg.prezius.hallmarking.testenvironment.mocks.MockProfiles.MOCK_JEAPRESTCLIENT;
import static ch.admin.bazg.prezius.hallmarking.testenvironment.mocks.MockProfiles.MOCK_MESSAGESENDER;
import static ch.admin.bazg.prezius.hallmarking.testenvironment.mocks.MockProfiles.MOCK_RESTCLIENT;
import static ch.admin.bazg.prezius.hallmarking.testenvironment.mocks.MockProfiles.TEST;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT,
        properties = {
                "jeap.security.oauth2.resourceserver.authorization-server.issuer=" + JwsBuilder.DEFAULT_ISSUER,
                "jeap.security.oauth2.resourceserver.authorization-server.jwk-set-uri=http://localhost:8081/prezius-hallmarking/.well-known/jwks.json"
        }
)
@ActiveProfiles({TEST, MOCK_RESTCLIENT, MOCK_JEAPRESTCLIENT, MOCK_MESSAGESENDER})
@Import({JeapOAuth2IntegrationTestResourceConfiguration.class})
@Provider("bazg-prezius-hallmarking-scs")
@PactBroker(providerBranch = "master")
@AllowOverridePactUrl
@IgnoreNoPactsToVerify
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@TestExecutionListeners(value = {TrustStorePropertyListener.class}, mergeMode = TestExecutionListeners.MergeMode.MERGE_WITH_DEFAULTS)
@Sql(scripts = {"/cleanup.sql"}, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
class HallmarkingPactProviderTest {

    private final StorageHelper storageHelper;
    private final HallmarkingGenerator hallmarkingGenerator;
    private final PositionContextGenerator positionContextGenerator;

    @MockitoBean
    private GetLastModifiedHallmarkingQuery getLastModifiedHallmarkingQuery;
    @MockitoBean
    private GetPositionHallmarkingUseCase getPositionHallmarkingUseCase;
    private static final String POSITION_ID = "20c68243-e6b6-41c1-b75f-c5166fbea8da";
    private static final String ORDER_ID = "45e23c27-3b64-4baa-8b5b-00273adf45c4";
    private static final String ORDER_BUSINESS_ID = "orderBusinessId";

    @MockitoBean
    private GetPositionsPort getPositionsPort;
    @MockitoBean
    private GetOrdersPort getOrdersPort;
    @MockitoBean
    private GetComplaintsPort getComplaintsPort;

    @BeforeEach
    void setUp(final PactVerificationContext context) {
        // If there are no pacts there will be no context.
        if (context != null) {
            context.setTarget(new HttpTestTarget("localhost", 8081, "/"));
        }
    }

    @TestTemplate
    @ExtendWith(PactVerificationInvocationContextProvider.class)
    void testPacts(final PactVerificationContext context) {
        // If there are no pacts there will be no context.
        if (context != null) {
            context.verifyInteraction();
        }
    }

    @State("Two hallmarkings for position 20c68243-e6b6-41c1-b75f-c5166fbea8da exist")
    @SuppressWarnings("unused")
    void initStateTwoHallmarkingsForPositionExist() {
        final var hallmarking1 = hallmarkingGenerator.generate(h -> h
                .hallmarkingType(Hallmarking.HallmarkingType.SINGLE_SWISS)
                .hallmarkingMethod(Hallmarking.HallmarkingMethod.MECHANICAL)
                .hallmarkingToolReference("CHE 123.456.789")
        );
        final var hallmarking2 = hallmarkingGenerator.generate(h -> h
                .hallmarkingType(Hallmarking.HallmarkingType.SINGLE_INTERNATIONAL)
                .hallmarkingMethod(Hallmarking.HallmarkingMethod.LASER)
                .hallmarkingToolReference("CHE 987.654.321")
        );
        final var positionContext = storageHelper.store(positionContextGenerator.generate(pc -> pc
                .positionId(UUID.fromString(POSITION_ID))
                .orderBusinessId(ORDER_BUSINESS_ID)
                .hallmarkings(List.of(hallmarking1, hallmarking2))
        ));

        final Position position = mock();
        when(position.getId()).thenReturn(UUID.fromString(POSITION_ID));
        when(position.getOrderId()).thenReturn(UUID.fromString(ORDER_ID));
        when(getPositionsPort.getPositionById(UUID.fromString(POSITION_ID))).thenReturn(position);
        when(getComplaintsPort.getAllByOrderId(UUID.fromString(ORDER_ID))).thenReturn(List.of());
    }

    @State("Audit hallmarking information for order 'orderBusinessId' exists")
    @SuppressWarnings("unused")
    void initStateAuditHallmarkingInformationExist() {
        final LocalDateTime modifiedDate = LocalDateTime.of(2024, 3, 9, 10, 0, 0);
        final Hallmarking hallmarking = this.hallmarkingGenerator.generate(hm -> hm
                .auditMetadata(new AuditMetadata(UserAuditMetadata.ofUser("John", "Doe"), modifiedDate))
        );
        when(getLastModifiedHallmarkingQuery.get(ORDER_BUSINESS_ID)).thenReturn(Optional.of(hallmarking));
    }
}
