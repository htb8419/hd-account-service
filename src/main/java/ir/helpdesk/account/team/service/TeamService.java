package ir.helpdesk.account.team.service;

import ir.helpdesk.account.common.dynamicquery.DynamicQueryService;
import ir.helpdesk.account.common.dynamicquery.model.DataListRequest;
import ir.helpdesk.account.common.dynamicquery.model.DataListResponse;
import ir.helpdesk.account.team.dto.TeamInfo;
import ir.helpdesk.account.team.entity.Team;
import ir.helpdesk.account.tenant.service.TenantService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TeamService {
    private final TeamRepository teamRepository;
    private final TenantService tenantService;
    private final DynamicQueryService dynamicQueryService;

    @Transactional
    public UUID createTeam(String teamName) {
        Team team = new Team();
        team.setName(teamName);
        team.setEnabled(true);
        team.setTenant(tenantService.getCurrentTenant());
        return teamRepository.save(team).getUid();
    }

    @Transactional(readOnly = true)
    public TeamInfo getTeamInfo(UUID teamUid) {
        Team team = teamRepository.findByUid(teamUid);
        return toDto(team);
    }

    @Transactional(readOnly = true)
    public DataListResponse<TeamInfo> list(DataListRequest listRequest) {
        var context = DynamicQueryService.Context.builder().build();
        return dynamicQueryService.handleQuery(listRequest,
                Team.class,
                cb -> cb.where("tenant").eq(tenantService.getCurrentTenant()),
                this::toDto,
                context);
    }

    private TeamInfo toDto(Team team) {
        return new TeamInfo(team.getName(), team.getEnabled());
    }
}
