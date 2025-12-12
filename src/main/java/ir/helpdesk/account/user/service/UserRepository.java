package ir.helpdesk.account.user.service;

import ir.helpdesk.account.user.dto.UserView;
import ir.helpdesk.account.user.entity.Role;
import ir.helpdesk.account.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Set;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {

    @Query("select r from User u join u.roles r where u.username = :username")
    Set<Role> findRolesByUsername(String username);

    UserView findByUid(UUID uid);

    User findUserByUid_AndEnabledIsTrue(UUID uid);
}
