package ir.helpdesk.account.common.dynamicquery.model;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class SortClause {
    private String field;
    private String dir;
}
