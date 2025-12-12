package ir.helpdesk.account.user.dto;

import jakarta.validation.constraints.NotEmpty;

import java.util.Set;

public record CreateUserRequest(@NotEmpty String username,
                                @NotEmpty String fullName,
                                @NotEmpty String password,
                                Set<String> roles) {
}
