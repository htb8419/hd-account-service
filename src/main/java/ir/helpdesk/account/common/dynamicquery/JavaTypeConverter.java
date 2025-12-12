package ir.helpdesk.account.common.dynamicquery;

import ir.helpdesk.account.common.util.DateTimeUtil;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.util.ObjectUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;

public class JavaTypeConverter {

    private static final String CURRENT_DATE = "current_date";
    private static final String CURRENT_TIMESTAMP = "current_timestamp";

    private static final DateTimeFormatter ISO_DATE = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final DateTimeFormatter ISO_TIME = DateTimeFormatter.ISO_LOCAL_TIME;

    public static Object convert(Object value, Class<?> targetType, boolean truncateDate) {
        if (value == null) return null;

        return switch (targetType) {
            case Class<?> t when t == Double.class || t == double.class -> Double.valueOf(value.toString());
            case Class<?> t when t == Float.class || t == float.class -> Float.valueOf(value.toString());
            case Class<?> t when t == Long.class || t == long.class -> Long.valueOf(value.toString());
            case Class<?> t when t == Integer.class || t == int.class -> Integer.valueOf(value.toString());
            case Class<?> t when t == Short.class || t == short.class -> Short.valueOf(value.toString());
            case Class<?> t when t == Boolean.class || t == boolean.class -> Boolean.valueOf(value.toString());

            case Class<?> t when t == Date.class -> parseDate(value, truncateDate);
            case Class<?> t when t == LocalDateTime.class -> parseLocalDateTime(value, truncateDate);
            case Class<?> t when t == LocalDate.class -> parseLocalDate(value);
            case Class<?> t when t == LocalTime.class -> parseLocalTime(value);

            case Class<?> t when t == UUID.class -> UUID.fromString(value.toString());

            case Class<?> t when t.isEnum() -> Enum.valueOf((Class<Enum>) t, value.toString());

            default -> value;
        };
    }

    // --------------------------------------------------------------
    // DATE CONVERSIONS
    // --------------------------------------------------------------

    private static Date parseDate(Object input, boolean truncate) {
        if (input instanceof Date d) {
            return truncate ? DateUtils.truncate(d, Calendar.DAY_OF_MONTH) : d;
        }
        if (input instanceof String str) {
            if (equalsIgnoreCase(str, CURRENT_DATE)) {
                return truncate ? DateUtils.truncate(new Date(), Calendar.DAY_OF_MONTH) : new Date();
            }
            if (equalsIgnoreCase(str, CURRENT_TIMESTAMP)) {
                return new Date();
            }

            try {
                Date d = DateTimeUtil.parseToDate(str);
                return truncate ? DateUtils.truncate(d, Calendar.DAY_OF_MONTH) : d;
            } catch (Exception ignored) {
                throw new IllegalArgumentException("Invalid date format: " + str);
            }
        }

        throw new IllegalArgumentException("Unsupported Date conversion: " + input);
    }

    private static LocalDateTime parseLocalDateTime(Object input, boolean truncate) {
        if (input instanceof LocalDateTime ldt)
            return truncateTime(ldt, truncate);

        if (input instanceof String str) {

            if (equalsIgnoreCase(str, CURRENT_DATE))
                return truncateTime(LocalDateTime.now(), truncate);

            if (equalsIgnoreCase(str, CURRENT_TIMESTAMP))
                return LocalDateTime.now();

            try {
                LocalDateTime ldt = DateTimeUtil.parseToLocalDateTime(str);
                return truncateTime(ldt, truncate);
            } catch (Exception ignored) {
                throw new IllegalArgumentException("Invalid LocalDateTime format: " + str);
            }
        }

        throw new IllegalArgumentException("Unsupported LocalDateTime conversion: " + input);
    }

    private static LocalDate parseLocalDate(Object input) {
        if (input instanceof LocalDate ld)
            return ld;

        if (input instanceof String str) {
            try {
                return LocalDate.parse(str, ISO_DATE);
            } catch (Exception ignored) {
                throw new IllegalArgumentException("Invalid LocalDate format: " + str);
            }
        }

        throw new IllegalArgumentException("Unsupported LocalDate conversion: " + input);
    }

    private static LocalTime parseLocalTime(Object input) {
        if (input instanceof LocalTime lt)
            return lt;

        if (input instanceof String str) {
            try {
                return LocalTime.parse(str, ISO_TIME);
            } catch (Exception ignored) {
                throw new IllegalArgumentException("Invalid LocalTime format: " + str);
            }
        }

        throw new IllegalArgumentException("Unsupported LocalTime conversion: " + input);
    }

    private static LocalDateTime truncateTime(LocalDateTime ldt, boolean truncate) {
        return truncate ? ldt.truncatedTo(ChronoUnit.DAYS) : ldt;
    }

    private static boolean equalsIgnoreCase(String a, String b) {
        return a != null && a.equalsIgnoreCase(b);
    }

    // --------------------------------------------------------------
    // COLLECTION HELPERS
    // --------------------------------------------------------------

    static Collection<Object> convertToObjectArrayIfNeeded(Object value, Class<?> type) {
        if (value == null) return List.of();

        List<Object> list = new ArrayList<>();

        if (value.getClass().isArray()) {
            list.addAll(Arrays.asList((Object[]) value));
        } else if (value instanceof Collection<?> col) {
            list.addAll(col);
        } else {
            list.add(value);
        }

        return correctCollectionType(list, type, false);
    }

    static Collection<Object> correctCollectionType(Collection<?> collection, Class<?> targetType, boolean truncateDate) {
        if (collection == null || ObjectUtils.isEmpty(collection) || targetType == null)
            return List.of();

        return collection.stream().filter(Objects::nonNull)
                .map(o -> (o.getClass() == targetType) ? o : convert(o, targetType, truncateDate))
                .toList();
    }
}
