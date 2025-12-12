package ir.helpdesk.account.common.dynamicquery;

import com.blazebit.persistence.CriteriaBuilder;
import ir.helpdesk.account.common.dynamicquery.model.DataListRequest;
import ir.helpdesk.account.common.dynamicquery.model.SortClause;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

import static ir.helpdesk.account.common.dynamicquery.model.SortDirection.DESC;

@Slf4j
@Component
@RequiredArgsConstructor
public class DynamicOrderQuery {
    private static final SortClause DEFAULT_SORT_CLAUSE = SortClause.builder().field("id").dir(DESC.toString()).build();

    public void apply(DataListRequest request,
                      DynamicQueryService.Context context,
                      CriteriaBuilder<?> criteriaBuilder) {
        List<SortClause> requestSorts = request.getSorts();
        var primarySort = getPrimarySort(context);
        primarySort.stream()
                .filter(p -> requestSorts.stream().noneMatch(r -> r.getField().equals(p.getField())))
                .forEach(requestSorts::add);

        for (SortClause sortClause : requestSorts) {
            criteriaBuilder.orderBy(sortClause.getField(), !DESC.equals(sortClause.getDir()));
        }
    }

    private Collection<SortClause> getPrimarySort(DynamicQueryService.Context context) {
        List<SortClause> primarySort = context.getPrimarySort();
        if (primarySort == null || primarySort.isEmpty()) {
            return Collections.singletonList(DEFAULT_SORT_CLAUSE);
        }
        boolean hasIdentitySort = primarySort.stream()
                .anyMatch(p -> p.getField().equals(DEFAULT_SORT_CLAUSE.getField()));
        if (!hasIdentitySort) {
            primarySort.add(DEFAULT_SORT_CLAUSE);
        }
        return primarySort;
    }
}
