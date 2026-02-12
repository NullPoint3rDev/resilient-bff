package mockuser.controller;


import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class MockUserController {

    UserRecord user = new UserRecord(1L, "John", "john.email@email");

    @GetMapping("/users/me")
    public ResponseEntity<UserRecord> getUser() {
        return ResponseEntity.ok(user);
    }

    public record UserRecord(Long id, String name, String email) {
    }
}
