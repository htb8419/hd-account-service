package ir.helpdesk.account.team.entity;

import ir.helpdesk.account.common.model.BaseEntity;
import ir.helpdesk.account.user.entity.User;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Data
@EqualsAndHashCode(callSuper=true)
@NoArgsConstructor
@AllArgsConstructor
public class TeamMember extends BaseEntity <Integer>{

    @ManyToOne(fetch = FetchType.LAZY)
    private Team team;
    @ManyToOne(fetch = FetchType.LAZY)
    private User user;
    private Boolean active;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
}
