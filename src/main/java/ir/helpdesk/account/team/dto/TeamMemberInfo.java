package ir.helpdesk.account.team.dto;

import java.time.LocalDateTime;

public record TeamMemberInfo (String username, String fulName,
                              LocalDateTime starDate,
                              LocalDateTime endDate,
                              boolean isActive){
}
