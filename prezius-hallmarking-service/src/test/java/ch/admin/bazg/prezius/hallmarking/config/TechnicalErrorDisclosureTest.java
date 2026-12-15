package ch.admin.bazg.prezius.hallmarking.config;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class TechnicalErrorDisclosureTest {
    @ParameterizedTest
    @ValueSource(strings = {"database", "unexpected"})
    void handleException_whenTechnicalFailure_thenReturnGenericResponse(String kind) throws Exception {
        var mockMvc = MockMvcBuilders.standaloneSetup(new FailingController())
                .setControllerAdvice(new GlobalExceptionHandler()).build();
        mockMvc.perform(get("/api/failure/" + kind))
                .andExpect(status().isInternalServerError())
                .andExpect(content().string("Internal server error"));
    }

    @RestController
    static class FailingController {
        @GetMapping("/api/failure/{kind}")
        String fail(@PathVariable String kind) {
            String detail = "ALVA487_PRIVATE SELECT secret_column FROM internal_schema.secret_table JDBC org.postgresql.Driver";
            if (kind.equals("database")) {
                throw new DataIntegrityViolationException(detail);
            }
            throw new RuntimeException(detail);
        }
    }
}
