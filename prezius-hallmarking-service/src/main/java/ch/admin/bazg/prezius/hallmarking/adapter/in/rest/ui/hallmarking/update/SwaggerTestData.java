package ch.admin.bazg.prezius.hallmarking.adapter.in.rest.ui.hallmarking.update;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class SwaggerTestData {

    public static final String UPDATE_HALLMARKING_REQUEST_DTO = """
            {
                    "hallmarkingType": "SINGLE_SWISS",
                    "hallmarkingMethod": "MECHANICAL",
                    "hallmarkingToolReference": "ref"
            }
            """;
}
