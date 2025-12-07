package ir.helpdesk.account.user.entity;

import ir.helpdesk.account.common.model.BaseEntity;
import ir.helpdesk.account.tenant.entity.Tenant;
import jakarta.persistence.*;
import lombok.*;

import java.util.Set;

@Entity
@Table(name = "app_user")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class User extends BaseEntity<Integer> {
    @Column(nullable = false)
    private String username;
    private String password;
    private String fullName;
    private Boolean enabled;

    @ManyToOne(fetch = FetchType.LAZY)
    private Tenant tenant;

    @ManyToMany
    @JoinTable(name = "user_role"
            , joinColumns = @JoinColumn(name = "user_id", table = "app_user")
            , inverseJoinColumns = @JoinColumn(name = "role_id", table = "role"))
    private Set<Role> roles;
}
