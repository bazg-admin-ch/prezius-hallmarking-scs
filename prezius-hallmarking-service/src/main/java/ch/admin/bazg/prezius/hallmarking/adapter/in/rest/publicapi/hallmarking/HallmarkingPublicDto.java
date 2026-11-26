package ch.admin.bazg.prezius.hallmarking.adapter.in.rest.publicapi.hallmarking;

import ch.admin.bazg.prezius.hallmarking.domain.Hallmarking;

import java.time.LocalDateTime;
import java.util.UUID;

record HallmarkingPublicDto(
        UUID id,
        UUID positionId,
        String orderBusinessId,
        Hallmarking.HallmarkingType hallmarkingType,
        Hallmarking.HallmarkingMethod hallmarkingMethod,
        String hallmarkingToolReference,
        LocalDateTime creationDate,
        LocalDateTime deletionDate) {}
