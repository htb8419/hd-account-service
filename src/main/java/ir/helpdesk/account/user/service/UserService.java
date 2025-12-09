package ir.helpdesk.account.user.service;

import ir.helpdesk.account.tenant.service.TenantService;
import ir.helpdesk.account.user.dto.CreateUserRequest;

import ir.helpdesk.account.user.dto.UserView;
import ir.helpdesk.account.user.entity.Role;
import ir.helpdesk.account.user.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final TenantService tenantService;

    @Transactional
    public User createUser(CreateUserRequest request) {
        var user = User.builder()
                .username(request.username())
                .fullName(request.fullName())
                .password(request.password())
                .enabled(true)
                .tenant(tenantService.getCurrentTenant())
                .roles(mappingRoles(request.roles()))
                .build();
        return userRepository.save(user);
    }

    public Set<Role> findByUsername(String username) {
        return userRepository.findRolesByUsername(username);
    }

    public Set<Role> mappingRoles(Set<String> roles) {
        return roles.stream().map(roleRepository::findByName)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toSet());
    }

    public UserView findByUid(UUID userUid) {
        return userRepository.findByUid(userUid);
    }
}
