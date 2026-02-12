package bff.service;

import bff.dto.ProductDTO;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.reactor.circuitbreaker.operator.CircuitBreakerOperator;
import io.github.resilience4j.reactor.retry.RetryOperator;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryRegistry;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
public class ProductService {

    private final WebClient productServiceWebClient;
    private final CircuitBreakerRegistry circuitBreakerRegistry;
    private final RetryRegistry retryRegistry;
    private final CircuitBreaker circuitBreaker;
    private final Retry retry;

    public ProductService(@Qualifier("productWebClient") WebClient productServiceWebClient,
                          CircuitBreakerRegistry circuitBreakerRegistry, RetryRegistry retryRegistry) {
        this.productServiceWebClient = productServiceWebClient;
        this.circuitBreakerRegistry = circuitBreakerRegistry;
        this.retryRegistry = retryRegistry;
        this.circuitBreaker = circuitBreakerRegistry.circuitBreaker("productService");
        this.retry = retryRegistry.retry("productService");
    }

    public Mono<List<ProductDTO>> getProducts() {
        Mono<List<ProductDTO>> mono = this.productServiceWebClient.get().uri("/api/products").retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<ProductDTO>>() {});
        return mono.transformDeferred(RetryOperator.of(retry)).transformDeferred(CircuitBreakerOperator
                .of(circuitBreaker)).onErrorReturn(List.of());
    }
}
