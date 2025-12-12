package ir.helpdesk.account.user;

import ir.helpdesk.account.common.dynamicquery.model.DataListRequest;
import ir.helpdesk.account.user.dto.CreateUserRequest;
import ir.helpdesk.account.user.dto.UserInfo;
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
    public ResponseEntity<UserInfo> getUserInfo(@PathVariable UUID userUid) {
        var user = userService.findByUid(userUid);
        return ResponseEntity.ok(user);
    }

    @PostMapping("/list")
    public ResponseEntity<?> listUsers(@RequestBody DataListRequest listRequest) {
        var dataListResponse = userService.list(listRequest);
        return ResponseEntity.ok(dataListResponse);
    }
}
