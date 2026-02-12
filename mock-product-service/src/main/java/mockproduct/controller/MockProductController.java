package mockproduct.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api")
public class MockProductController {

    @GetMapping("/products")
    public ResponseEntity<List<ProductRecord>> getProducts() {
        List<ProductRecord> list = List.of(new ProductRecord(1L, "milk", 20),
                new ProductRecord(2L, "bread", 40),
                new ProductRecord(3L, "coke", 60));
        return ResponseEntity.ok(list);
    }

    public record ProductRecord(Long id, String name, Integer price) {
    }
}
