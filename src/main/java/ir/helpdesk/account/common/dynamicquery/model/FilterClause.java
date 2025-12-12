package ir.helpdesk.account.common.dynamicquery.model;

import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FilterClause {
    private String field;
    private Object value;
    private Operator operator;
    private Logic logic;
    private List<FilterClause> filters;
    private boolean disable;
    private boolean truncateDate;
    private boolean ignoreCase;
}
