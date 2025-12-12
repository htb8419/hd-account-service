package ir.helpdesk.account.team;

import ir.helpdesk.account.common.dynamicquery.model.DataListRequest;
import ir.helpdesk.account.team.dto.CreateTeamRequest;
import ir.helpdesk.account.team.dto.TeamInfo;
import ir.helpdesk.account.team.service.TeamService;
import ir.helpdesk.account.user.dto.CreateUserRequest;
import ir.helpdesk.account.user.dto.UserInfo;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/team")
@RequiredArgsConstructor
public class TeamController {
private final TeamService teamService;

    @PostMapping
    public ResponseEntity<UUID> create(@Validated @RequestBody CreateTeamRequest createRequest) {
        var teamUid = teamService.createTeam(createRequest.teamName());
        return ResponseEntity.ok(teamUid);
    }

    @GetMapping("/{teamUid}")
    public ResponseEntity<TeamInfo> getUserInfo(@PathVariable UUID teamUid) {
        var teamInfo = teamService.getTeamInfo(teamUid);
        return ResponseEntity.ok(teamInfo);
    }

    @PostMapping("/list")
    public ResponseEntity<?> listUsers(@RequestBody DataListRequest listRequest) {
        var dataListResponse = teamService.list(listRequest);
        return ResponseEntity.ok(dataListResponse);
    }
}
