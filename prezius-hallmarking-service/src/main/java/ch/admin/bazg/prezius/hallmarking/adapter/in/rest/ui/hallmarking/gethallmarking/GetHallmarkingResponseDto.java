package ch.admin.bazg.prezius.hallmarking.adapter.in.rest.ui.hallmarking.gethallmarking;

import ch.admin.bazg.prezius.hallmarking.domain.Hallmarking;

import java.util.UUID;

record GetHallmarkingResponseDto(UUID id,
                                 Hallmarking.HallmarkingType hallmarkingType,
                                 Hallmarking.HallmarkingMethod hallmarkingMethod,
                                 String hallmarkingToolReference,
                                 UUID positionId) {}
