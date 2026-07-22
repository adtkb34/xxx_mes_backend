package com.metoak.mes.common.util;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.metoak.mes.common.MOException;
import com.metoak.mes.common.annotate.FieldCode;
import com.metoak.mes.common.annotate.FieldCodeMapper;
import com.metoak.mes.common.mapping.ProcessMappingRegistry;
import com.metoak.mes.dto.OptionDto;
import com.metoak.mes.enums.DefaultValueEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Slf4j
@Component
public class FieldExtractor {

    private static final String RESULT_TABLE = "mo_process_step_production_result";
    private static final DateTimeFormatter LOCAL_DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Autowired
    private ApplicationContext applicationContext;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public static List<OptionDto> extractValFields(Class<?> clazz) {
        List<OptionDto> result = new ArrayList<>();
        Set<String> seenNos = new HashSet<>();

        for (Field field : clazz.getDeclaredFields()) {
            FieldCode annotation = field.getAnnotation(FieldCode.class);
            if (annotation != null && "val".equals(annotation.type())) {
                String no = annotation.no();
                String name = FieldCodeMapper.resolveLabel(field, annotation);
                if (seenNos.add(no)) {
                    result.add(new OptionDto(no, name));
                }
            }
        }

        return result;
    }

    public List<Object> getFieldValuesByNo(ProcessMappingRegistry.ProcessMapping processMapping,
                                           String stepNo,
                                           String no,
                                           String start,
                                           String end,
                                           Integer device,
                                           Integer limit) {
        Class<?> entityClass = processMapping.getEntityClass();
        ResolvedField resolved = resolveValField(entityClass, no);

        if (requiresPassRecordJoin(device, start, end)) {
            return queryWithPassRecordJoin(
                    entityClass,
                    stepNo,
                    resolved,
                    start,
                    end,
                    device,
                    limit
            );
        }

        return queryLegacy(processMapping, resolved, limit);
    }

    private boolean requiresPassRecordJoin(Integer device, String start, String end) {
        return device != null || StringUtils.hasText(start) || StringUtils.hasText(end);
    }

    private List<Object> queryWithPassRecordJoin(Class<?> entityClass,
                                                 String stepNo,
                                                 ResolvedField resolved,
                                                 String start,
                                                 String end,
                                                 Integer device,
                                                 Integer limit) {
        TableName tableNameAnnotation = entityClass.getAnnotation(TableName.class);
        if (tableNameAnnotation == null) {
            throw new IllegalArgumentException("实体缺少@TableName注解: " + entityClass.getSimpleName());
        }

        String fkColumn = resolvePassRecordFkColumn(entityClass);
        if (fkColumn == null) {
            throw new IllegalArgumentException(
                    "工序明细表未关联过站记录，无法按设备或时间筛选: " + entityClass.getSimpleName());
        }

        String detailTable = tableNameAnnotation.value();
        int fetchLimit = limit * 10;

        StringBuilder passRecordSubquery = new StringBuilder("SELECT id, start_time FROM ")
                .append(RESULT_TABLE)
                .append(" WHERE step_type_no = ?");

        List<Object> params = new ArrayList<>();
        params.add(stepNo);

        if (device != null) {
            passRecordSubquery.append(" AND station_num = ?");
            params.add(device);
        }

        LocalDateTime startTime = parseDateTime(start);
        LocalDateTime endTime = parseDateTime(end);
        if (startTime != null) {
            passRecordSubquery.append(" AND start_time >= ?");
            params.add(startTime);
        }
        if (endTime != null) {
            passRecordSubquery.append(" AND start_time <= ?");
            params.add(endTime);
        }

        passRecordSubquery.append(" ORDER BY start_time DESC, id DESC LIMIT ?");
        params.add(fetchLimit);

        StringBuilder sql = new StringBuilder("SELECT t.")
                .append(resolved.columnName())
                .append(" AS val FROM (")
                .append(passRecordSubquery)
                .append(") r INNER JOIN ")
                .append(detailTable)
                .append(" t ON t.")
                .append(fkColumn)
                .append(" = r.id WHERE t.")
                .append(resolved.columnName())
                .append(" IS NOT NULL ORDER BY r.start_time DESC, t.id DESC LIMIT ?");
        params.add(fetchLimit);

        List<Object> rawValues = jdbcTemplate.query(
                sql.toString(),
                (rs, rowNum) -> rs.getObject("val"),
                params.toArray()
        );

        return filterAndLimitValues(rawValues, resolved.field(), limit);
    }

    private <T> List<Object> queryLegacy(ProcessMappingRegistry.ProcessMapping processMapping,
                                         ResolvedField resolved,
                                         Integer limit) {
        Class<?> entityClass = processMapping.getEntityClass();
        Class<?> serviceClass = processMapping.getServiceClass();

        QueryWrapper<T> queryWrapper = new QueryWrapper<>();
        queryWrapper.isNotNull(resolved.columnName());
        queryWrapper.orderByDesc("id").last("LIMIT " + (limit * 10));

        try {
            Object service = applicationContext.getBean(serviceClass);
            Method listMethod = serviceClass.getMethod("list", Wrapper.class);
            @SuppressWarnings("unchecked")
            List<T> entityList = (List<T>) listMethod.invoke(service, queryWrapper);

            List<Object> values = new ArrayList<>();
            for (T entity : entityList) {
                Field field = entity.getClass().getDeclaredField(resolved.fieldName());
                field.setAccessible(true);
                Object val = field.get(entity);
                if (isMeaningfulValue(field, val)) {
                    values.add(val);
                }
            }
            return values.subList(0, Math.min(limit, values.size()));
        } catch (Exception e) {
            Throwable cause = e instanceof InvocationTargetException
                    ? ((InvocationTargetException) e).getTargetException()
                    : e;
            String errorMsg = String.format(
                    "获取字段值失败: 实体类=%s, 服务类=%s, 字段名=%s, 列名=%s, 错误=%s",
                    entityClass.getSimpleName(),
                    serviceClass.getSimpleName(),
                    resolved.fieldName(),
                    resolved.columnName(),
                    cause.getMessage()
            );
            log.error(errorMsg, cause);
            throw new MOException(errorMsg, -1);
        }
    }

    private List<Object> filterAndLimitValues(List<Object> rawValues, Field field, Integer limit) {
        List<Object> values = new ArrayList<>();
        for (Object val : rawValues) {
            if (isMeaningfulValue(field, val)) {
                values.add(val);
            }
        }
        return values.subList(0, Math.min(limit, values.size()));
    }

    private boolean isMeaningfulValue(Field field, Object val) {
        if (val == null) {
            return false;
        }
        Object defaultVal = DefaultValueEnum.getDefault(field.getType());
        if (defaultVal == null) {
            return true;
        }
        if (val instanceof Number && defaultVal instanceof Number) {
            double v = ((Number) val).doubleValue();
            double d = ((Number) defaultVal).doubleValue();
            return Math.abs(v - d) / Math.max(Math.abs(v), 1e-10) > 1e-6;
        }
        return !val.equals(defaultVal);
    }

    static LocalDateTime parseDateTime(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        String trimmed = value.trim();
        try {
            if (trimmed.endsWith("Z")) {
                return LocalDateTime.parse(trimmed.substring(0, trimmed.length() - 1));
            }
            if (trimmed.contains("T")) {
                return LocalDateTime.parse(trimmed, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
            }
            return LocalDateTime.parse(trimmed, LOCAL_DATE_TIME);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("非法时间格式: " + value, ex);
        }
    }

    private ResolvedField resolveValField(Class<?> entityClass, String no) {
        for (Field field : entityClass.getDeclaredFields()) {
            FieldCode annotation = field.getAnnotation(FieldCode.class);
            if (annotation != null && "val".equals(annotation.type()) && annotation.no().equals(no)) {
                return new ResolvedField(field.getName(), camelToUnderline(field.getName()), field);
            }
        }
        throw new IllegalArgumentException("参数编号 " + no + " 未在 " + entityClass.getSimpleName() + " 中找到对应字段");
    }

    private String resolvePassRecordFkColumn(Class<?> entityClass) {
        for (Field field : entityClass.getDeclaredFields()) {
            if ("moProcessStepProductionResultId".equals(field.getName())) {
                return camelToUnderline(field.getName());
            }
        }
        return null;
    }

    private String camelToUnderline(String camelCase) {
        if (camelCase == null || camelCase.isEmpty()) {
            return camelCase;
        }

        StringBuilder result = new StringBuilder();
        result.append(Character.toLowerCase(camelCase.charAt(0)));

        for (int i = 1; i < camelCase.length(); i++) {
            char c = camelCase.charAt(i);
            if (Character.isUpperCase(c)) {
                result.append('_').append(Character.toLowerCase(c));
            } else {
                result.append(c);
            }
        }

        return result.toString();
    }

    private record ResolvedField(String fieldName, String columnName, Field field) {
    }
}
