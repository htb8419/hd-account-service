package ir.helpdesk.account.common.dynamicquery.model;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Map;

@Getter
@Setter
@Builder(toBuilder = true)
public class DataListRequest {
    private int take;
    private int skip;
    private FilterClause filter;
    private List<SortClause> sorts;
    private Map<String, Object> data;
}
