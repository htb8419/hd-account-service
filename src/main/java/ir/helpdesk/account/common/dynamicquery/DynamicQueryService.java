package ir.helpdesk.account.common.dynamicquery;

import com.blazebit.persistence.CriteriaBuilder;
import com.blazebit.persistence.CriteriaBuilderFactory;
import com.blazebit.persistence.PagedList;
import com.blazebit.persistence.PaginatedCriteriaBuilder;
import ir.helpdesk.account.common.dynamicquery.model.*;
import ir.helpdesk.account.common.dynamicquery.model.DataListResponse.MetadataKeys;

import jakarta.persistence.EntityManager;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.function.Function;

import static ir.helpdesk.account.common.dynamicquery.model.SortDirection.DESC;

@Slf4j
@Component
@RequiredArgsConstructor
public final class DynamicQueryService {

    private static final SortClause DEFAULT_SORT_CLAUSE = SortClause.builder().field("id").dir(DESC.toString()).build();

    private final DynamicWhereClause whereClause;
    private final DynamicOrderQuery orderQuery;
    private final EntityManager em;
    private final CriteriaBuilderFactory cbf;

    public <T, R> DataListResponse<R> handleQuery(DataListRequest request,
                                                  Class<T> targetType,
                                                  Function<T, R> mapper) {
        return handleQuery(request, targetType, mapper, Context.EMPTY);
    }

    public <T, R> DataListResponse<R> handleQuery(DataListRequest request,
                                                  Class<T> targetType,
                                                  Function<T, R> mapper,
                                                  Context context) {
        return handleQuery(request, targetType, cb -> cb, mapper, context);
    }

    @SuppressWarnings("unchecked")
    public <T, R> DataListResponse<R> handleQuery(DataListRequest request,
                                                  Class<T> targetType,
                                                  Function<CriteriaBuilder<T>,
                                                          CriteriaBuilder<T>> modifyCriteria,
                                                  Function<T, R> mapper) {
        return handleQuery(request, targetType, modifyCriteria, mapper, Context.EMPTY);
    }

    @SuppressWarnings("unchecked")
    public <T, R> DataListResponse<R> handleQuery(DataListRequest request,
                                                  Class<T> targetType,
                                                  Function<CriteriaBuilder<T>,
                                                          CriteriaBuilder<T>> modifyCriteria,
                                                  Function<T, R> mapper,
                                                  Context context) {
        replaceFields(request.getFilter(), context);
        replaceSortFields(request, context);

        CriteriaBuilder<T> criteriaBuilder = buildCriteria(targetType);
        criteriaBuilder = modifyCriteria.apply(criteriaBuilder);

        whereClause.apply(request, criteriaBuilder);
        orderQuery.apply(request, context, criteriaBuilder);

        var pagedList = (PagedList<T>) applyPagination(request, criteriaBuilder).getResultList();
        var list = pagedList.stream()
                .map(mapper).toList();
        var metadata = Map.of(
                MetadataKeys.rootEntity.name(), targetType.getName(),
                MetadataKeys.isAuditable.name(), true,
                MetadataKeys.fields.name(), context.getFieldsMap()
        );
        return DataListResponse.<R>builder()
                .data(list)
                .totalCount(pagedList.getTotalSize())
                .page(pagedList.getPage())
                .pageSize(pagedList.getSize())
                .metadata(metadata)
                .build();
    }

    private PaginatedCriteriaBuilder<?> applyPagination(DataListRequest request, CriteriaBuilder<?> cb) {
        return cb.page(request.getSkip(), request.getTake()).withInlineCountQuery(false);
    }

    private void replaceFields(FilterClause filter, Context context) {
        if (filter == null) {
            return;
        }
        if (StringUtils.hasText(filter.getField())) {
            filter.setField(context.findFieldPathWithAlias(filter.getField()));
        }
        if (filter.getFilters() != null) {
            filter.getFilters().forEach(filterClause -> replaceFields(filterClause, context));
        }
    }

    private void replaceSortFields(DataListRequest request, Context context) {
        List<SortClause> sortClauses = new ArrayList<>();
        List<SortClause> requestSorts = request.getSorts();
        if (requestSorts != null) {
            for (SortClause sortClause : requestSorts) {
                String fieldPath = context.findFieldPathWithAlias(sortClause.getField());
                sortClauses.add(SortClause.builder().field(fieldPath).dir(sortClause.getDir()).build());
            }
        }
        request.setSorts(sortClauses);
    }

    private <T> CriteriaBuilder<T> buildCriteria(Class<T> targetType) {
        return cbf.create(em, targetType);
    }

    @Getter
    @AllArgsConstructor
    public static class Context {
        public static Context EMPTY = Context.builder()
                .fieldsMap(Collections.emptyMap())
                .primarySort(DEFAULT_SORT_CLAUSE)
                .build();
        private Set<FieldAttribute> fieldsMap;
        private List<SortClause> primarySort;

        public static ContextBuilder builder() {
            return new ContextBuilder();
        }

        public String findFieldPathWithAlias(String alias) {
            return getFieldsMap().stream()
                    .filter(fieldAttribute -> fieldAttribute.alias().equals(alias))
                    .findFirst()
                    .map(FieldAttribute::path)
                    .orElseGet(() -> alias);
        }

        public static class ContextBuilder {
            private final List<SortClause> primarySort = new ArrayList<>();
            private final Set<FieldAttribute> fieldAttributes = new HashSet<>();

            ContextBuilder() {
            }

            public ContextBuilder fieldsMap(final Map<String, String> fieldsMap) {
                fieldsMap.forEach(this::addField);
                return this;
            }

            public ContextBuilder addField(final String alias, String path) {
                return addField(alias, path, true);
            }

            public ContextBuilder addField(final String alias, String path, boolean sortable) {
                return addField(new FieldAttribute(alias, path, sortable));
            }

            public ContextBuilder addField(final FieldAttribute field) {
                fieldAttributes.add(field);
                return this;
            }

            public ContextBuilder primarySort(final SortClause primarySort) {
                this.primarySort.add(primarySort);
                return this;
            }

            public Context build() {
                return new Context(fieldAttributes, this.primarySort);
            }
        }
    }
}
