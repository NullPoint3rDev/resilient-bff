package bff.service;

import bff.dto.ProductDTO;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.retry.RetryConfig;
import io.github.resilience4j.retry.RetryRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ProductServiceTest {

    @Mock
    private WebClient webClient;

    @Mock
    private WebClient.RequestHeadersUriSpec requestHeadersUriSpec;

    @Mock
    private WebClient.RequestHeadersSpec requestHeadersSpec;

    @Mock
    private WebClient.ResponseSpec responseSpec;

    private ProductService productService;

    @BeforeEach
    void setUp() {
        CircuitBreakerRegistry circuitBreakerRegistry = CircuitBreakerRegistry.of(CircuitBreakerConfig.ofDefaults());
        RetryRegistry retryRegistry = RetryRegistry.of(RetryConfig.ofDefaults());

        when(webClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri("/api/products")).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);

        productService = new ProductService(webClient, circuitBreakerRegistry, retryRegistry);
    }

    @Test
    void getProducts_returnsProducts_whenWebClientSucceeds() {
        ProductDTO p1 = new ProductDTO();
        p1.setId(1L);
        p1.setName("milk");
        p1.setPrice(20);
        ProductDTO p2 = new ProductDTO();
        p2.setId(2L);
        p2.setName("bread");
        p2.setPrice(40);
        List<ProductDTO> expected = List.of(p1, p2);

        when(responseSpec.bodyToMono(any(ParameterizedTypeReference.class)))
                .thenReturn(Mono.just(expected));

        StepVerifier.create(productService.getProducts())
                .expectNextMatches(list ->
                        list.size() == 2 && list.get(0).getId().equals(1L) && "milk".equals(list.get(0).getName()) && list.get(0).getPrice() == 20 &&
                        list.get(1).getId().equals(2L) && "bread".equals(list.get(1).getName()) && list.get(1).getPrice() == 40)
                .verifyComplete();

    }

    @Test
    void getProducts_returnsFallback_whenWebClientFails() {
        when(responseSpec.bodyToMono(any(ParameterizedTypeReference.class)))
                .thenReturn(Mono.error(new RuntimeException("connection refused")));

        StepVerifier.create(productService.getProducts())
                .expectNextMatches(List::isEmpty)
                .verifyComplete();
    }
}
