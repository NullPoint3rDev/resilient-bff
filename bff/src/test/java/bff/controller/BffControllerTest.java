package bff.controller;

import bff.dto.ProductDTO;
import bff.dto.UserDTO;
import bff.service.ProductService;
import bff.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import java.util.List;
import static org.mockito.Mockito.when;

@WebFluxTest(controllers = BffController.class)
public class BffControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockBean
    private UserService userService;

    @MockBean
    private ProductService productService;

    @Test
    void getUserDashboard_returns200_withUserAndProducts() {
        UserDTO user = new UserDTO();
        user.setId(1L);
        user.setName("John");
        user.setEmail("john@example.com");

        ProductDTO p1 = new ProductDTO();
        p1.setId(1L);
        p1.setName("milk");
        p1.setPrice(20);

        List<ProductDTO> products = List.of(p1);

        when(userService.getUser()).thenReturn(Mono.just(user));
        when(productService.getProducts()).thenReturn(Mono.just(products));

        webTestClient.get()
                .uri("/api/dashboard")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.user.id").isEqualTo(1)
                .jsonPath("$.user.name").isEqualTo("John")
                .jsonPath("$.user.email").isEqualTo("john@example.com")
                .jsonPath("$.products").isArray()
                .jsonPath("$.products.length()").isEqualTo(1)
                .jsonPath("$.products[0].id").isEqualTo(1)
                .jsonPath("$.products[0].name").isEqualTo("milk")
                .jsonPath("$.products[0].price").isEqualTo(20);
    }

    @Test
    void getUserDashboard_returns200_withFallbackUser_whenUserServiceFails() {
        UserDTO fallbackUser = new UserDTO();
        fallbackUser.setId(null);
        fallbackUser.setName(null);
        fallbackUser.setEmail(null);

        List<ProductDTO> products = List.of();
        when(userService.getUser()).thenReturn(Mono.just(fallbackUser));
        when(productService.getProducts()).thenReturn(Mono.just(products));

        webTestClient.get()
                .uri("/api/dashboard")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.user.id").isEmpty()
                .jsonPath("$.user.name").isEmpty()
                .jsonPath("$.products").isArray()
                .jsonPath("$.products.length()").isEqualTo(0);
    }
}
