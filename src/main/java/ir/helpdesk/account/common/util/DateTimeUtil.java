package ir.helpdesk.account.common.util;

import lombok.experimental.UtilityClass;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.TemporalAccessor;
import java.util.Date;

@UtilityClass
public class DateTimeUtil {

    private static final DateTimeFormatter[] FORMATTERS = {
            DateTimeFormatter.ISO_OFFSET_DATE_TIME,
            DateTimeFormatter.ISO_ZONED_DATE_TIME,
            DateTimeFormatter.ISO_LOCAL_DATE_TIME,
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"),
            DateTimeFormatter.ofPattern("yyyy-MM-dd")
    };

    public static LocalDateTime parseToLocalDateTime(String input) {
        if (input == null || input.isBlank()) return null;

        String text = input.trim();

        for (DateTimeFormatter formatter : FORMATTERS) {
            try {
                TemporalAccessor ta = formatter.parse(text);
                if (ta instanceof OffsetDateTime odt) return odt.toLocalDateTime();
                if (ta instanceof ZonedDateTime zdt) return zdt.toLocalDateTime();
                return LocalDateTime.from(ta);
            } catch (DateTimeParseException ignored) {
            }
        }

        throw new DateTimeParseException("Cannot parse date: " + text, text, 0);
    }

    public static LocalDate parseToLocalDate(String input) {
        return parseToLocalDateTime(input).toLocalDate();
    }

    public static Date parseToDate(String dateStr) {
        LocalDateTime localDateTime = parseToLocalDateTime(dateStr);
        return Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
    }
}