package bff.service;

import bff.dto.UserDTO;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.retry.RetryConfig;
import io.github.resilience4j.retry.RetryRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    private WebClient webClient;

    @Mock
    private WebClient.RequestHeadersUriSpec requestHeadersUriSpec;

    @Mock
    private WebClient.RequestHeadersSpec requestHeadersSpec;

    @Mock
    private WebClient.ResponseSpec responseSpec;

    private UserService userService;

    @BeforeEach
    void setUp() {
        CircuitBreakerRegistry circuitBreakerRegistry = CircuitBreakerRegistry.of(CircuitBreakerConfig.ofDefaults());
        RetryRegistry retryRegistry = RetryRegistry.of(RetryConfig.ofDefaults());

        when(webClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri("/api/users/me")).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);

        userService = new UserService(webClient, circuitBreakerRegistry, retryRegistry);
    }

    @Test
    void getUser_returnsUser_whenWebClientSucceeds() {
        UserDTO expected = new UserDTO();
        expected.setId(1L);
        expected.setName("John");
        expected.setEmail("john@email.email");

        when(responseSpec.bodyToMono(UserDTO.class)).thenReturn(Mono.just(expected));

        StepVerifier.create(userService.getUser())
                .expectNextMatches(dto ->
                        Long.valueOf(1L).equals(dto.getId()) &&
                        "John".equals(dto.getName()) &&
                        "john@email.email".equals(dto.getEmail()))
                .verifyComplete();
    }

    @Test
    void getUser_returnsFallback_whenWebClientFails() {
        when(responseSpec.bodyToMono(UserDTO.class)).thenReturn(Mono.error(new RuntimeException(
                "connection refused"
        )));

        StepVerifier.create((userService.getUser()))
                .expectNextMatches((dto -> dto.getId() == null &&
                        dto.getName() == null && dto.getEmail() == null))
                .verifyComplete();
    }
}
