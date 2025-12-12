package ir.helpdesk.account.user;

import ir.helpdesk.account.user.dto.CreateUserRequest;
import ir.helpdesk.account.user.entity.User;
import ir.helpdesk.account.user.service.UserRepository;
import ir.helpdesk.account.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class UserFixtures {
    private final UserRepository userRepository;
    private final UserService userService;

    public User createUser(String username, String fullName,Set<String> roles) {
        var createReq = new CreateUserRequest(username, fullName,  "password", roles);
       return userService.createUser(createReq);
    }

    public void deleteAllUsers() {
        userRepository.deleteAll();
    }
}
