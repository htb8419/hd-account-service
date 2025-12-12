package ir.helpdesk.account.team.service;

import ir.helpdesk.account.team.entity.Team;
import ir.helpdesk.account.team.entity.TeamMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface TeamRepository extends JpaRepository<Team, Integer> {

    Team findByUid(UUID uid);
}
