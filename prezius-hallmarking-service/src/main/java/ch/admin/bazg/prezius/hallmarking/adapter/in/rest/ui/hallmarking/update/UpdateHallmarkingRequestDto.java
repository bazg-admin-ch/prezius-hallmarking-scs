package ch.admin.bazg.prezius.hallmarking.adapter.in.rest.ui.hallmarking.update;

import ch.admin.bazg.prezius.hallmarking.domain.Hallmarking;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

record UpdateHallmarkingRequestDto(
        @JsonProperty("hallmarkingType")
        @NotNull
        Hallmarking.HallmarkingType hallmarkingType,
        @JsonProperty("hallmarkingMethod")
        @NotNull
        Hallmarking.HallmarkingMethod hallmarkingMethod,
        @JsonProperty("hallmarkingToolReference")
        @Size(max = 20, message = "The value must be less than or equal to 20")
        String hallmarkingToolReference

) {}
