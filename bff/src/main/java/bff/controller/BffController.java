package bff.controller;

import bff.dto.ProductDTO;
import bff.dto.UserDTO;
import bff.service.ProductService;
import bff.service.UserService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("/api")
public class BffController {

    private final UserService userService;
    private final ProductService productService;

    public BffController(UserService userService, ProductService productService) {
        this.userService = userService;
        this.productService = productService;
    }

    @GetMapping("/dashboard")
    public Mono<DashboardRecord> getUserDashboard() {
        return Mono.zip(userService.getUser(), productService.getProducts()).map(tuple ->
                new DashboardRecord(tuple.getT1(), tuple.getT2()));
    }

    public record DashboardRecord(UserDTO user, List<ProductDTO> products) {}
}
