package ir.helpdesk.account.team.entity;

import ir.helpdesk.account.common.model.BaseEntity;
import ir.helpdesk.account.tenant.entity.Tenant;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.Set;

@Entity
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class Team extends BaseEntity<Integer> {

    private String name;
    private Boolean enabled;
    @OneToMany(mappedBy = "team")
    private Set<TeamMember> members;
    @ManyToOne
    private Tenant tenant;
}
