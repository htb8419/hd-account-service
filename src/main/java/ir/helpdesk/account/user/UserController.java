package ir.helpdesk.account.user;

import ir.helpdesk.account.user.dto.CreateUserRequest;
import ir.helpdesk.account.user.entity.User;
import ir.helpdesk.account.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @PostMapping
    public ResponseEntity<UUID> createUser(CreateUserRequest createUserRequest) {
        User user = userService.createUser(createUserRequest);
        return ResponseEntity.ok(user.getUid());
    }

    @PostMapping("/{userUid}")
    public ResponseEntity<Void> getUserInfo(UUID userUid) {
        userService.findByUid(userUid);
    }
}
