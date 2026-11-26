package ch.admin.bazg.prezius.hallmarking.adapter.in.rest.ui.hallmarking.create;

import ch.admin.bazg.prezius.hallmarking.domain.Hallmarking;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

record HallmarkingCreationDto(
    @JsonProperty("positionId")
    @NotNull
    UUID positionId,

    @JsonProperty("hallmarkingType")
    @NotNull
    Hallmarking.HallmarkingType hallmarkingType,

    @JsonProperty("hallmarkingMethod")
    @NotNull
    Hallmarking.HallmarkingMethod hallmarkingMethod,

    @JsonProperty("hallmarkingToolReference")
    @Size(max = 20, message = "The value must be less than or equal to 20")
    String hallmarkingToolReference) {}
