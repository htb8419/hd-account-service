package ir.helpdesk.account.team.service;

import ir.helpdesk.account.team.entity.TeamMember;
import org.springframework.data.jpa.repository.JpaRepository;

interface TeamMemberRepository extends JpaRepository<TeamMember, Integer> {
}
