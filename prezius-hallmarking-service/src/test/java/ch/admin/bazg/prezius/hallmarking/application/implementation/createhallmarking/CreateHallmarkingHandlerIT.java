package ch.admin.bazg.prezius.hallmarking.application.implementation.createhallmarking;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.common.domain.order.Tenant;
import ch.admin.bazg.prezius.hallmarking.application.ports.in.usecase.CreateHallmarkingUseCase;
import ch.admin.bazg.prezius.hallmarking.domain.Hallmarking;
import ch.admin.bazg.prezius.hallmarking.domain.PositionContext;
import ch.admin.bazg.prezius.hallmarking.domain.exception.PositionContextNotFoundException;
import ch.admin.bazg.prezius.hallmarking.testenvironment.ITBase;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@RequiredArgsConstructor(onConstructor = @__(@Autowired))
class CreateHallmarkingHandlerIT extends ITBase {

    private final CreateHallmarkingHandler handlerUnderTest;

    @Test
    void createHallmarking_whenNoHallmarkingForPositionContextExists_newHallmarkingWillBeSaved() {
        final var input = new CreateHallmarkingUseCase.Input(
                UUID.randomUUID(),
                Hallmarking.HallmarkingType.DOUBLE, Hallmarking.HallmarkingMethod.BOTH,
                "reference", AuthorizationInfo.createCanAccessAll());
        final PositionContext positionContext = this.storageHelper.store(this.positionContextGenerator.generate(pc -> pc
                .positionId(input.positionId())
                .hallmarkings(List.of())
        ));

        final var result = handlerUnderTest.process(input);

        final Optional<Hallmarking> storedHallmarking = hallmarkingRepository.findAll().stream().findFirst();
        assertThat(storedHallmarking).isPresent();
        assertThat(result.getId()).isEqualTo(storedHallmarking.get().getId());
        assertThat(storedHallmarking.get().getPositionContext().getPositionId()).isEqualTo(input.positionId());
        assertThat(storedHallmarking.get().getHallmarkingType()).isEqualTo(input.hallmarkingType());
        assertThat(storedHallmarking.get().getHallmarkingMethod()).isEqualTo(input.hallmarkingMethod());
        assertThat(storedHallmarking.get().getHallmarkingToolReference()).isEqualTo(input.hallmarkingToolReference());
        assertThat(storedHallmarking.get().getCreationDate()).isNotNull();
        assertThat(storedHallmarking.get().getDeletionDate()).isNull();
        assertThat(storedHallmarking.get().getId()).isNotNull();
        assertThat(storedHallmarking.get().getPositionContext().getPositionId()).isEqualTo(positionContext.getPositionId());

        final PositionContext foundPositionContext = positionContextRepository.findByPositionIdWithFetchedHallmarkings(positionContext.getPositionId()).orElseThrow();
        assertThat(foundPositionContext.getHallmarkings()).hasSize(1);
    }

    @Test
    void createHallmarking_whenAnotherHallmarkingExistsForPositionContext_newHallmarkingWillBeSaved() {
        final Hallmarking hallmarking = this.hallmarkingGenerator.generate();
        final PositionContext positionContext = this.storageHelper.store(this.positionContextGenerator.generate(pc -> pc
                .positionId(UUID.randomUUID())
                .hallmarkings(List.of(hallmarking))
        ));
        final UUID alreadyExistingHallmarkingId = positionContext.getHallmarkings().getFirst().getId();

        final var input = new CreateHallmarkingUseCase.Input(
                positionContext.getPositionId(),
                Hallmarking.HallmarkingType.DOUBLE, Hallmarking.HallmarkingMethod.BOTH,
                "reference", AuthorizationInfo.createCanAccessAll());

        final var result = handlerUnderTest.process(input);

        final Optional<Hallmarking> storedHallmarking = hallmarkingRepository.findAll().stream()
                .filter(h -> !h.getId().equals(alreadyExistingHallmarkingId))
                .findFirst();
        assertThat(storedHallmarking).isPresent();
        assertThat(result.getId()).isEqualTo(storedHallmarking.get().getId());
        assertThat(storedHallmarking.get().getPositionContext().getPositionId()).isEqualTo(input.positionId());
        assertThat(storedHallmarking.get().getHallmarkingType()).isEqualTo(input.hallmarkingType());
        assertThat(storedHallmarking.get().getHallmarkingMethod()).isEqualTo(input.hallmarkingMethod());
        assertThat(storedHallmarking.get().getHallmarkingToolReference()).isEqualTo(input.hallmarkingToolReference());
        assertThat(storedHallmarking.get().getCreationDate()).isNotNull();
        assertThat(storedHallmarking.get().getDeletionDate()).isNull();
        assertThat(storedHallmarking.get().getId()).isNotNull();
        assertThat(storedHallmarking.get().getPositionContext().getPositionId()).isEqualTo(positionContext.getPositionId());

        final PositionContext foundPositionContext = positionContextRepository.findByPositionIdWithFetchedHallmarkings(positionContext.getPositionId()).orElseThrow();
        assertThat(foundPositionContext.getHallmarkings()).hasSize(2);

    }

    @Test
    void createHallmarking_whenPositionContextDoesNotExist_thenThrowException() {
        final var input = new CreateHallmarkingUseCase.Input(
                UUID.randomUUID(),
                Hallmarking.HallmarkingType.DOUBLE, Hallmarking.HallmarkingMethod.BOTH,
                "reference", AuthorizationInfo.createCanAccessAll());

        assertThrows(PositionContextNotFoundException.class, () -> handlerUnderTest.process(input));
    }

    @Test
    void createHallmarking_whenUseMayNotAccessTheHallmarking_thenThrowException() {
        final PositionContext positionContext = this.storageHelper.store(this.positionContextGenerator.generate(pc -> pc
                .positionId(UUID.randomUUID())
                .controlOffice(ControlOffice.BIEC)
                .hallmarkings(List.of())
        ));

        final var input = new CreateHallmarkingUseCase.Input(
                positionContext.getPositionId(),
                Hallmarking.HallmarkingType.DOUBLE, Hallmarking.HallmarkingMethod.BOTH,
                "reference", new AuthorizationInfo(false, List.of(), List.of(Tenant.NE)));

        assertThrows(AccessDeniedException.class, () -> handlerUnderTest.process(input));
    }

    @Test
    void createHallmarking_whenInputPositionIdIsNull_thenThrowException() {
        final var input = new CreateHallmarkingUseCase.Input(
                null, 
                Hallmarking.HallmarkingType.DOUBLE, Hallmarking.HallmarkingMethod.BOTH,
                "reference", AuthorizationInfo.createCanAccessAll());

        assertThrows(ConstraintViolationException.class, () -> handlerUnderTest.process(input));
    }

    @Test
    void createHallmarking_whenInputHallmarkingTypeIsNull_thenThrowException() {
        final var input = new CreateHallmarkingUseCase.Input(
                UUID.randomUUID(), 
                null, Hallmarking.HallmarkingMethod.BOTH,
                "reference", AuthorizationInfo.createCanAccessAll());

        assertThrows(ConstraintViolationException.class, () -> handlerUnderTest.process(input));
    }

    @Test
    void createHallmarking_whenInputHallmarkingMethodIsNull_thenThrowException() {
        final var input = new CreateHallmarkingUseCase.Input(
                UUID.randomUUID(), 
                Hallmarking.HallmarkingType.DOUBLE, null,
                "reference", AuthorizationInfo.createCanAccessAll());

        assertThrows(ConstraintViolationException.class, () -> handlerUnderTest.process(input));
    }

    @Test
    void createHallmarking_whenInputHallmarkingToolReferencesHasMoreThan20Chars_thenThrowException() {
        final var input = new CreateHallmarkingUseCase.Input(
                UUID.randomUUID(), 
                Hallmarking.HallmarkingType.DOUBLE, Hallmarking.HallmarkingMethod.BOTH,
                "123456789012345678901", AuthorizationInfo.createCanAccessAll());

        assertThrows(ConstraintViolationException.class, () -> handlerUnderTest.process(input));
    }
}
