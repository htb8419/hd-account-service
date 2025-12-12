package ir.helpdesk.account.user.service;

import ir.helpdesk.account.common.dynamicquery.DynamicQueryService;
import ir.helpdesk.account.common.dynamicquery.model.DataListRequest;
import ir.helpdesk.account.common.dynamicquery.model.DataListResponse;
import ir.helpdesk.account.tenant.service.TenantService;
import ir.helpdesk.account.user.dto.CreateUserRequest;
import ir.helpdesk.account.user.dto.UserInfo;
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
    private final DynamicQueryService dynamicQueryService;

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

    public UserInfo findByUid(UUID userUid) {
        UserView userView = userRepository.findByUid(userUid);
        return new UserInfo(userView.getUsername(), userView.getFullName(), userView.getEnabled());
    }

    public DataListResponse<UserInfo> list(DataListRequest listRequest) {
        var context = DynamicQueryService.Context.builder().build();
        return dynamicQueryService.handleQuery(listRequest,
                User.class,
                cb -> cb.where("tenant").eq(tenantService.getCurrentTenant()),
                this::toDto,
                context);
    }

    private UserInfo toDto(User  user) {
        return  new UserInfo(user.getUsername(), user.getFullName(), user.getEnabled());
    }

}
