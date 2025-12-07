package ir.helpdesk.account.user.dto;

import java.util.Set;

public record CreateUserRequest(String username,
                                String fullName,
                                String password,
                                Set<String> roles) {
}
