package ch.admin.bazg.prezius.hallmarking.adapter.out.rest.prezius.validation;

import ch.admin.bazg.prezius.hallmarking.application.ports.out.external.GetComplaintsPort;
import ch.admin.bazg.prezius.hallmarking.domain.valueobject.Complaint;
import ch.admin.bit.jeap.security.restclient.JeapOAuth2RestClientBuilderFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@Component
@Profile("!mock-restclient")
class PreziusValidationRestApiAdapter implements GetComplaintsPort {

    private final RestClient restClient;

    public PreziusValidationRestApiAdapter(@Value("${adapter.prezius.validation.api-url}") final String validationApiUrl,
                                           final JeapOAuth2RestClientBuilderFactory builder) {

        final var requestFactory = new JdkClientHttpRequestFactory();
        requestFactory.setReadTimeout(Duration.ofSeconds(3));
        restClient = builder
                .createForClientRegistryId("prezius-hallmarking-scs")
                .requestFactory(requestFactory)
                .baseUrl(validationApiUrl)
                .build();
    }

    @Override
    @Retryable
    public List<Complaint> getAllByOrderId(final UUID orderId) {
        return Objects.requireNonNull(restClient
                                              .get()
                                              .uri(uriBuilder -> uriBuilder.path("/api/public/orders/v2/%s/complaints".formatted(orderId))
                                                                           .build())
                                              .accept(MediaType.APPLICATION_JSON)
                                              .retrieve()
                                              .body(new ParameterizedTypeReference<Map<UUID, Complaint>>() {}))
                      .values()
                      .stream()
                      .toList();
    }
}
