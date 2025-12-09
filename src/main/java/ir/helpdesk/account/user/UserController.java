package ir.helpdesk.account.user;

import ir.helpdesk.account.user.dto.CreateUserRequest;
import ir.helpdesk.account.user.dto.UserView;
import ir.helpdesk.account.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @PostMapping
    public ResponseEntity<UUID> createUser(@Validated @RequestBody CreateUserRequest createUserRequest) {
        var user = userService.createUser(createUserRequest);
        return ResponseEntity.ok(user.getUid());
    }

    @GetMapping("/{userUid}")
    public ResponseEntity<UserView> getUserInfo(@PathVariable UUID userUid) {
        UserView userView = userService.findByUid(userUid);
        return ResponseEntity.ok(userView);
    }
}
