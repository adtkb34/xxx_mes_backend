package com.metoak.mes.common.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.temporal.ChronoField;

public class ParseUtil {

    public static Integer parseInteger(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        if (value instanceof Boolean) {
            return ((Boolean) value) ? 1 : 0;
        }
        if (value instanceof String) {
            String s = ((String) value).trim();
            if (s.isEmpty()) {
                return null;
            }
            return Integer.parseInt(s);
        }
        throw new IllegalArgumentException("Cannot convert to Integer: " + value);
    }

    public static LocalDateTime parseToLocalDateTime(Object value) {
        if (value == null) return null;

        String s = value.toString().trim();

        // 统一替换 T 为 空格
        s = s.replace("T", " ");

        // 支持秒后可选的毫秒
        DateTimeFormatter formatter = new DateTimeFormatterBuilder()
                .appendPattern("yyyy-MM-dd HH:mm:ss")
                .optionalStart()
                .appendFraction(ChronoField.MILLI_OF_SECOND, 0, 3, true)
                .optionalEnd()
                .toFormatter();

        return LocalDateTime.parse(s, formatter);
    }

    public static LocalDate parseToLocalDate(Object value) {
        if (value == null) return null;

        String s = value.toString().trim();

        if (s.length() == 10) {
            return LocalDate.parse(s);
        }

        // 超过 10 位说明是 datetime
        return parseToLocalDateTime(s).toLocalDate();
    }

}
