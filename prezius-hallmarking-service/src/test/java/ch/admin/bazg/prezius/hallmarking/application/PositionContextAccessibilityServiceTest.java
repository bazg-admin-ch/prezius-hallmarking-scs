package ch.admin.bazg.prezius.hallmarking.application;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.common.domain.order.Tenant;
import ch.admin.bazg.prezius.hallmarking.application.ports.out.persistence.GetPositionContextPort;
import ch.admin.bazg.prezius.hallmarking.application.service.PositionContextAccessibilityService;
import ch.admin.bazg.prezius.hallmarking.domain.exception.PositionContextNotFoundException;
import ch.admin.bazg.prezius.hallmarking.generator.PositionContextGenerator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PositionContextAccessibilityServiceTest {

    private final PositionContextGenerator positionContextGenerator = new PositionContextGenerator();
    @Mock
    private GetPositionContextPort getPositionContextPort;

    @InjectMocks
    private PositionContextAccessibilityService serviceUnderTest;

    @ParameterizedTest(name = "When authorizationInfo is {0} and allowed tenant is BAZG then throw exception?: {1}")
    @MethodSource("provideArguments")
    void validateAccessibility(final AuthorizationInfo authorizationInfo, final boolean expectedHasAccess) {
        final var positionContext = positionContextGenerator.generate(pc -> pc.controlOffice(ControlOffice.BASC));

        if (expectedHasAccess) {
            assertDoesNotThrow(() -> serviceUnderTest.validateAccessibility(positionContext, authorizationInfo));
        } else {
            assertThrows(AccessDeniedException.class, () -> serviceUnderTest.validateAccessibility(positionContext, authorizationInfo));
        }
    }

    @Test
    void validateAccessibilityByPositionId_whenPositionContextIsDoesNotExist_thenThrowException() {
        final var positionId = UUID.randomUUID();
        when(getPositionContextPort.findByPositionId(positionId)).thenReturn(Optional.empty());
        final var authInfo = AuthorizationInfo.createCanAccessAll();

        assertThrows(PositionContextNotFoundException.class, () -> serviceUnderTest.validateAccessibilityByPositionId(positionId, authInfo));
    }

    @ParameterizedTest(name = "When authorizationInfo is {0} and allowed tenant is BAZG then throw exception?: {1}")
    @MethodSource("provideArguments")
    void validateAccessibilityByPositionId(final AuthorizationInfo authorizationInfo, final boolean expectedHasAccess) {
        final var positionContext = positionContextGenerator.generate(pc -> pc.controlOffice(ControlOffice.BASC));
        final var positionId = positionContext.getPositionId();
        when(getPositionContextPort.findByPositionId(positionId)).thenReturn(Optional.of(positionContext));

        if (expectedHasAccess) {
            assertDoesNotThrow(() -> serviceUnderTest.validateAccessibilityByPositionId(positionContext.getPositionId(), authorizationInfo));
        } else {
            assertThrows(AccessDeniedException.class, () -> serviceUnderTest.validateAccessibilityByPositionId(positionId, authorizationInfo));
        }
    }

    @Test
    void validateAccessibilityByOrderBusinessId_whenPositionContextIsDoesNotExist_thenThrowException() {
        when(getPositionContextPort.findControlOfficeByOrderBusinessId(anyString())).thenReturn(Optional.empty());
        final var authInfo = AuthorizationInfo.createCanAccessAll();

        assertThrows(PositionContextNotFoundException.class, () -> serviceUnderTest.validateAccessibilityByOrderBusinessId("other", authInfo));
    }

    @ParameterizedTest(name = "When authorizationInfo is {0} and allowed tenant is BAZG then throw exception?: {1}")
    @MethodSource("provideArguments")
    void validateAccessibilityByOrderBusinessId(final AuthorizationInfo authorizationInfo, final boolean expectedHasAccess) {
        final ControlOffice allowedControlOffice = ControlOffice.BASC;
        final String orderBusinessId = "ORDER_123";
        when(getPositionContextPort.findControlOfficeByOrderBusinessId(orderBusinessId)).thenReturn(Optional.of(allowedControlOffice));

        if (expectedHasAccess) {
            assertDoesNotThrow(() -> serviceUnderTest.validateAccessibilityByOrderBusinessId(orderBusinessId, authorizationInfo));
        } else {
            assertThrows(AccessDeniedException.class, () -> serviceUnderTest.validateAccessibilityByOrderBusinessId(orderBusinessId, authorizationInfo));
        }
    }

    private static Stream<Arguments> provideArguments() {
        return Stream.of(
                Arguments.of(new AuthorizationInfo(true, List.of(), List.of()), true),
                Arguments.of(new AuthorizationInfo(false, List.of(), List.of(Tenant.BAZG)), true),
                Arguments.of(new AuthorizationInfo(false, List.of(), List.of(Tenant.NE)), false),
                Arguments.of(new AuthorizationInfo(false, List.of(), List.of()), false));
    }

}

