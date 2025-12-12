package ir.helpdesk.account.common.dynamicquery;

import com.blazebit.persistence.*;
import ir.helpdesk.account.common.dynamicquery.model.DataListRequest;
import ir.helpdesk.account.common.dynamicquery.model.FilterClause;
import ir.helpdesk.account.common.dynamicquery.model.Operator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Set;

import static ir.helpdesk.account.common.dynamicquery.model.Operator.*;

@Slf4j
@Component
@RequiredArgsConstructor
class DynamicWhereClause {
    private static final String DATE_TRUNC_EXP = "DATE_TRUNC('DAY', %s)";
    private static final Set<Operator> IGNORE_VALUE_OPERATORS =
            Set.of(IS_NULL, IS_NOT_NULL);

    private static boolean needsTruncation(Class<?> type, boolean truncate) {
        return truncate && (Date.class.isAssignableFrom(type) || LocalDateTime.class.isAssignableFrom(type));
    }

    public void apply(DataListRequest request, CriteriaBuilder<?> cb) {
        applyFilters(request.getFilter(), cb, cb, true);
    }

    // --------------------------------------------------------------------
    // Filtering Router
    // --------------------------------------------------------------------
    private BaseWhereBuilder<?> applyFilters(
            FilterClause root,
            BaseWhereBuilder<?> where,
            CriteriaBuilder<?> builder,
            boolean closeOr) {

        if (root == null || root.getFilters() == null || root.getFilters().isEmpty())
            return where;

        return switch (root.getLogic()) {
            case AND -> applyAndClause(where, builder, root.getFilters());
            case OR -> applyOrClause(where, builder, closeOr, root.getFilters());
        };
    }

    // --------------------------------------------------------------------
    // AND Logic
    // --------------------------------------------------------------------
    private BaseWhereBuilder<?> applyAndClause(
            BaseWhereBuilder<?> parent,
            CriteriaBuilder<?> builder,
            List<FilterClause> filters) {

        BaseWhereBuilder<?> and = getAndBlock(parent);

        for (FilterClause clause : filters) {
            if (clause.isDisable()) continue;
            Path path = builder.getPath(clause.getField());

            and = (hasChildFilters(clause))
                    ? applyFilters(clause, and, builder, true)
                    : applySingleFilter(clause, and, path);
        }

        return endAndIfNeeded(and);
    }

    // --------------------------------------------------------------------
    // OR Logic
    // --------------------------------------------------------------------
    private BaseWhereBuilder<?> applyOrClause(
            BaseWhereBuilder<?> parent,
            CriteriaBuilder<?> builder,
            boolean closeOr,
            List<FilterClause> filters) {

        BaseWhereBuilder<?> or = getOrBlock(parent);

        for (FilterClause clause : filters) {
            if (clause.isDisable()) continue;
            Path path = builder.getPath(clause.getField());

            or = (hasChildFilters(clause))
                    ? applyFilters(clause, or, builder, false)
                    : applySingleFilter(clause, or, path);
        }
        return closeOr ? endOrIfNeeded(or) : or;
    }

    // --------------------------------------------------------------------
    // Filter Dispatcher
    // --------------------------------------------------------------------
    private BaseWhereBuilder<?> applySingleFilter(
            FilterClause filter,
            BaseWhereBuilder<?> cb,
            Path path) {

        Operator op = filter.getOperator();
        Object value = filter.getValue();

        if (value == null && !IGNORE_VALUE_OPERATORS.contains(op))
            throw new IllegalArgumentException("Null value not allowed for operator: " + op);

        Class<?> type = path.getJavaType();

        if (shouldConvertValue(op)) {
            try {
                value = JavaTypeConverter.convert(value, type, filter.isTruncateDate());
            } catch (Exception e) {
                log.error("Value conversion failed: " + e.getMessage());
            }
        }

        routeOperator(cb, value, op, path, type, filter);
        return cb;
    }

    // --------------------------------------------------------------------
    // Operator Router
    // --------------------------------------------------------------------
    private void routeOperator(
            BaseWhereBuilder<?> cb,
            Object value,
            Operator op,
            Path field,
            Class<?> type,
            FilterClause filter) {

        String path = field.getPath();
        boolean ignoreCase = filter.isIgnoreCase();

        switch (op) {
            case EQ -> eq(cb, value, field, ignoreCase);
            case NEQ -> neq(cb, value, field, ignoreCase);
            case GT -> cb.where(path).gt(value);
            case GTE -> cb.where(path).ge(value);
            case LT -> cb.where(path).lt(value);
            case LTE -> cb.where(path).le(value);
            case LIKE -> like(cb, value, field, ignoreCase);
            case NOT_LIKE -> notLike(cb, value, field, ignoreCase);
            case STARTS_WITH -> startsWith(cb, value, field, ignoreCase);
            case ENDS_WITH -> endsWith(cb, value, field, ignoreCase);
            case IS_NULL -> cb.where(path).isNull();
            case IS_NOT_NULL -> cb.where(path).isNotNull();
            case IN -> in(cb, value, type, path);
            case NOT_IN -> notIn(cb, value, type, path);
            case BETWEEN -> between(cb, value, type, field, filter.isTruncateDate());
            case TRUNC_EQ -> truncDate(cb, path).eq(value);
            case TRUNC_NEQ -> truncDate(cb, path).notEq(value);
            case TRUNC_GTE -> truncDate(cb, path).ge(value);
            case TRUNC_GT -> truncDate(cb, path).gt(value);
            case TRUNC_LT -> truncDate(cb, path).lt(value);
            case TRUNC_LTE -> truncDate(cb, path).le(value);
        }
    }

    // --------------------------------------------------------------------
    // Operators
    // --------------------------------------------------------------------
    private RestrictionBuilder<?> truncDate(BaseWhereBuilder<?> cb, String path) {
        return cb.where(DATE_TRUNC_EXP.formatted(path));
    }

    private void in(BaseWhereBuilder<?> cb, Object value, Class<?> type, String path) {
        var list = JavaTypeConverter.convertToObjectArrayIfNeeded(value, type);
        if (!list.isEmpty())
            cb.where(path).in(list);
    }

    private void notIn(BaseWhereBuilder<?> cb, Object value, Class<?> type, String path) {
        var list = JavaTypeConverter.convertToObjectArrayIfNeeded(value, type);
        if (!list.isEmpty())
            cb.where(path).notIn(list);
    }

    private void between(
            BaseWhereBuilder<?> cb,
            Object value,
            Class<?> type,
            Path field,
            boolean truncDate) {

        if (!(value instanceof Collection<?> list) || list.size() != 2) {
            throw new IllegalArgumentException("BETWEEN expects exactly 2 values");
        }

        String path = field.getPath();
        String expr = needsTruncation(type, truncDate)
                ? DATE_TRUNC_EXP.formatted(path)
                : path;
        var values = JavaTypeConverter.correctCollectionType(list, type, truncDate).toArray();
        cb.where(expr).between(values[0]).and(values[1]);
    }

    // --------------------------------------------------------------------
    // LIKE operators
    // --------------------------------------------------------------------
    private String lower(Object v) {
        return v.toString().trim().toLowerCase();
    }

    private void startsWith(BaseWhereBuilder<?> cb, Object value, Path path, boolean ignoreCase) {
        String valueStr = value.toString().trim();
        if (ignoreCase) {
            valueStr = lower(valueStr);
        }
        cb.where(path.getPath()).like(ignoreCase).value(valueStr + "%").noEscape();
    }

    private void endsWith(BaseWhereBuilder<?> cb, Object value, Path path, boolean ignoreCase) {
        String valueStr = value.toString().trim();
        if (ignoreCase) {
            valueStr = lower(valueStr);
        }
        cb.where(path.getPath()).like(ignoreCase).value("%" + valueStr).noEscape();
    }

    private void like(BaseWhereBuilder<?> cb, Object value, Path f, boolean ignoreCase) {
        String p = f.getPath();
        var val = value.toString().trim();
        if (ignoreCase) {
            val = lower(val);
        }
        cb.where(p).like(ignoreCase).value("%" + val + "%").noEscape();
    }

    private void notLike(BaseWhereBuilder<?> cb, Object v, Path f, boolean ignoreCase) {
        String p = f.getPath();
        String pattern = ignoreCase ? "%" + lower(v) + "%" : "%" + v.toString().trim() + "%";

        if (cb instanceof CriteriaBuilder<?> root) {
            root.whereOr()
                    .where(p).isNull()
                    .where(p).notLike(!ignoreCase).value(pattern).noEscape()
                    .endOr();
            return;
        }

        WhereOrBuilder<?> or = (WhereOrBuilder<?>) cb;
        or.where(p).isNull().where(p).notLike(!ignoreCase).value(pattern).noEscape();
    }

    // --------------------------------------------------------------------
    // EQ and NEQ
    // --------------------------------------------------------------------
    private void eq(BaseWhereBuilder<?> cb, Object v, Path f, boolean ignoreCase) {
        String p = f.getPath();
        switch (v) {
            case String s when ignoreCase -> cb.where("LOWER(" + p + ")").eq(lower(s));
            case String s -> cb.where(p).eq(s.trim());
            default -> cb.where(p).eq(v);
        }
    }

    private void neq(BaseWhereBuilder<?> cb, Object v, Path f, boolean ignoreCase) {
        String p = f.getPath();

        if (cb instanceof CriteriaBuilder<?> root) {
            buildNotEqualOr(root.whereOr(), v, p, ignoreCase).endOr();
            return;
        }
        buildNotEqualOr(((WhereOrBuilder<?>) cb), v, p, ignoreCase);
    }

    private WhereOrBuilder<?> buildNotEqualOr(
            WhereOrBuilder<?> or,
            Object value,
            String path,
            boolean ignoreCase) {

        return switch (value) {
            case String s when ignoreCase -> or.where(path).isNull()
                    .where("LOWER(" + path + ")").notEq(lower(s));
            case String s -> or.where(path).isNull()
                    .where(path).notEq(s.trim());
            default -> or.where(path).isNull()
                    .where(path).notEq(value);
        };
    }

    // --------------------------------------------------------------------
    // Helpers
    // --------------------------------------------------------------------
    private boolean shouldConvertValue(Operator op) {
        return !IGNORE_VALUE_OPERATORS.contains(op)
               && !List.of(IN, NOT_IN, BETWEEN).contains(op);
    }

    private boolean hasChildFilters(FilterClause c) {
        return c.getFilters() != null && !c.getFilters().isEmpty();
    }

    private BaseWhereBuilder<?> getAndBlock(BaseWhereBuilder<?> b) {
        return (b instanceof WhereOrBuilder<?> or)
                ? or.whereAnd()
                : b;
    }

    private BaseWhereBuilder<?> getOrBlock(BaseWhereBuilder<?> b) {
        return switch (b) {
            case WhereAndBuilder<?> and -> and.whereOr();
            case CriteriaBuilder<?> root -> root.whereOr();
            default -> b;
        };
    }

    private BaseWhereBuilder<?> endAndIfNeeded(BaseWhereBuilder<?> b) {
        return (b instanceof WhereAndBuilder<?> and)
                ? (BaseWhereBuilder<?>) and.endAnd()
                : b;
    }

    private BaseWhereBuilder<?> endOrIfNeeded(BaseWhereBuilder<?> b) {
        return (b instanceof WhereOrBuilder<?> or)
                ? (BaseWhereBuilder<?>) or.endOr()
                : b;
    }
}
