package bff.service;

import bff.dto.UserDTO;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryRegistry;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import io.github.resilience4j.reactor.circuitbreaker.operator.CircuitBreakerOperator;
import io.github.resilience4j.reactor.retry.RetryOperator;

@Service
public class UserService {

    private final WebClient userServiceWebClient;
    private final CircuitBreakerRegistry circuitBreakerRegistry;
    private final RetryRegistry retryRegistry;
    private final CircuitBreaker circuitBreaker;
    private final Retry retry;

    public UserService(@Qualifier("userWebClient") WebClient userServiceWebClient,
                       CircuitBreakerRegistry circuitBreakerRegistry, RetryRegistry retryRegistry) {
        this.userServiceWebClient = userServiceWebClient;
        this.circuitBreakerRegistry = circuitBreakerRegistry;
        this.retryRegistry = retryRegistry;
        this.circuitBreaker = circuitBreakerRegistry.circuitBreaker("userService");
        this.retry = retryRegistry.retry("userService");
    }

    public Mono<UserDTO> getUser() {
        Mono<UserDTO> mono = this.userServiceWebClient.get().uri("/api/users/me")
                .retrieve().bodyToMono(UserDTO.class);
        return mono.transformDeferred(RetryOperator.of(retry)).transformDeferred(CircuitBreakerOperator
                .of(circuitBreaker)).onErrorReturn(new UserDTO());
    }
}
