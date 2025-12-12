package ir.helpdesk.account.team.service;

import ir.helpdesk.account.team.dto.TeamMemberInfo;
import ir.helpdesk.account.team.entity.Team;
import ir.helpdesk.account.team.entity.TeamMember;
import ir.helpdesk.account.user.entity.User;
import ir.helpdesk.account.user.service.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TeamMemberService {
    private final TeamMemberRepository teamMemberRepository;
    private final TeamRepository teamRepository;
    private final UserRepository userRepository;


    @Transactional
    public UUID addTeamMember(UUID teamUid, UUID userUid) {
        Team team = teamRepository.findByUid(teamUid);
        TeamMember teamMember = new TeamMember();
        teamMember.setTeam(team);
        teamMember.setUser(userRepository.findUserByUid_AndEnabledIsTrue(userUid));
        teamMember.setActive(true);
        return teamMemberRepository.save(teamMember).getUid();
    }

    @Transactional(readOnly = true)
    public List<TeamMemberInfo> findTeamMembers(UUID teamUid) {
        return teamRepository.findByUid(teamUid).getMembers()
                .stream()
                .map(this::mapTeamMember)
                .toList();
    }

    private TeamMemberInfo mapTeamMember(TeamMember tm) {
        User user = tm.getUser();
        return new TeamMemberInfo(user.getUsername(),
                user.getFullName(),
                tm.getStartDate(),
                tm.getEndDate(),
                tm.getActive()
        );
    }
}
