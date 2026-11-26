package ch.admin.bazg.prezius.hallmarking.adapter.in.rest.ui.hallmarking.create;

import ch.admin.bazg.prezius.hallmarking.domain.Hallmarking;

import java.util.UUID;

record CreateHallmarkingResponseDto(
        UUID id,
        Hallmarking.HallmarkingType hallmarkingType,
        Hallmarking.HallmarkingMethod hallmarkingMethod,
        String hallmarkingToolReference,
        UUID positionId) {}
