package ir.helpdesk.account.team.dto;

import java.util.UUID;

public record CreateTeamMemberRequest(UUID teamUid, UUID userUid) {
}
