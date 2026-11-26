package ch.admin.bazg.prezius.hallmarking.adapter.in.rest.test;

import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class TestApiSwaggerConfig {

    @Bean
    GroupedOpenApi testApi() {
        return GroupedOpenApi.builder()
                             .group("TEST API")
                             .pathsToMatch("/api/test/**")
                             .packagesToScan(this.getClass().getPackageName())
                             .build();
    }

}
