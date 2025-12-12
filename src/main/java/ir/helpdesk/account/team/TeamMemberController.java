package ir.helpdesk.account.team;


import ir.helpdesk.account.team.dto.CreateTeamMemberRequest;
import ir.helpdesk.account.team.dto.TeamMemberInfo;
import ir.helpdesk.account.team.service.TeamMemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/team-member")
@RequiredArgsConstructor
public class TeamMemberController {
    private final TeamMemberService teamMemberService;

    @PostMapping
    public ResponseEntity<UUID> create(@Validated @RequestBody CreateTeamMemberRequest createRequest) {
        var teamMemberUid = teamMemberService.addTeamMember(createRequest.teamUid(), createRequest.userUid());
        return ResponseEntity.ok(teamMemberUid);
    }
    @GetMapping ("{teamUid}")
    public ResponseEntity<List<TeamMemberInfo>> getTeamMembers(@PathVariable UUID teamUid) {
        var teamMembers = teamMemberService.findTeamMembers(teamUid);
        return ResponseEntity.ok(teamMembers);
    }
}
