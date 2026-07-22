package com.metoak.mes.common.util;

import com.metoak.mes.common.mapping.ProcessMappingRegistry;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FieldExtractorTest {

    @Mock
    private JdbcTemplate jdbcTemplate;

    @InjectMocks
    private FieldExtractor fieldExtractor;

    @Test
    @DisplayName("parseDateTime 支持 yyyy-MM-dd HH:mm:ss")
    void parseDateTime_supportsLocalPattern() {
        LocalDateTime parsed = FieldExtractor.parseDateTime("2025-06-01 08:30:00");
        assertEquals(LocalDateTime.of(2025, 6, 1, 8, 30, 0), parsed);
    }

    @Test
    @DisplayName("parseDateTime 支持 ISO-8601")
    void parseDateTime_supportsIsoPattern() {
        LocalDateTime parsed = FieldExtractor.parseDateTime("2025-06-01T08:30:00");
        assertEquals(LocalDateTime.of(2025, 6, 1, 8, 30, 0), parsed);
    }

    @Test
    @DisplayName("parseDateTime 支持 ISO-8601 Z 后缀")
    void parseDateTime_supportsIsoZPattern() {
        LocalDateTime parsed = FieldExtractor.parseDateTime("2025-06-01T08:30:00Z");
        assertEquals(LocalDateTime.of(2025, 6, 1, 8, 30, 0), parsed);
    }

    @Test
    @DisplayName("parseDateTime 空值返回 null")
    void parseDateTime_blankReturnsNull() {
        assertNull(FieldExtractor.parseDateTime(null));
        assertNull(FieldExtractor.parseDateTime("  "));
    }

    @Test
    @DisplayName("parseDateTime 非法格式抛错")
    void parseDateTime_invalidThrows() {
        assertThrows(IllegalArgumentException.class, () -> FieldExtractor.parseDateTime("not-a-date"));
    }

    @Test
    @DisplayName("带 device/时间筛选时先查过站表子查询再 JOIN 明细表")
    @SuppressWarnings("unchecked")
    void getFieldValuesByNo_withDeviceAndTime_usesPassRecordSubquery() {
        when(jdbcTemplate.query(anyString(), any(RowMapper.class), any(Object[].class)))
                .thenReturn(List.of(0.82f, 0.85f));

        ProcessMappingRegistry.ProcessMapping mapping = ProcessMappingRegistry.get("007");
        List<Object> values = fieldExtractor.getFieldValuesByNo(
                mapping,
                "007",
                "003",
                "2025-06-01 00:00:00",
                "2025-06-02 00:00:00",
                1,
                30
        );

        assertEquals(2, values.size());

        ArgumentCaptor<String> sqlCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Object[]> paramsCaptor = ArgumentCaptor.forClass(Object[].class);
        verify(jdbcTemplate).query(sqlCaptor.capture(), any(RowMapper.class), paramsCaptor.capture());

        String sql = sqlCaptor.getValue();
        assertTrue(sql.contains("SELECT id, start_time FROM mo_process_step_production_result"));
        assertTrue(sql.contains("INNER JOIN mo_lens_mtf_checking"));
        assertTrue(sql.contains("station_num = ?"));
        assertTrue(sql.contains("start_time >= ?"));
        assertTrue(sql.contains("start_time <= ?"));

        Object[] params = paramsCaptor.getValue();
        assertEquals("007", params[0]);
        assertEquals(1, params[1]);
        assertEquals(LocalDateTime.of(2025, 6, 1, 0, 0, 0), params[2]);
        assertEquals(LocalDateTime.of(2025, 6, 2, 0, 0, 0), params[3]);
        assertEquals(300, params[4]);
        assertEquals(300, params[5]);
    }

    @Test
    @DisplayName("仅 device 筛选时过站子查询不含时间条件")
    @SuppressWarnings("unchecked")
    void getFieldValuesByNo_withDeviceOnly_omitsTimeFilters() {
        when(jdbcTemplate.query(anyString(), any(RowMapper.class), any(Object[].class)))
                .thenReturn(List.of(1.0f));

        ProcessMappingRegistry.ProcessMapping mapping = ProcessMappingRegistry.get("007");
        fieldExtractor.getFieldValuesByNo(mapping, "007", "003", null, null, 2, 10);

        ArgumentCaptor<String> sqlCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Object[]> paramsCaptor = ArgumentCaptor.forClass(Object[].class);
        verify(jdbcTemplate).query(sqlCaptor.capture(), any(RowMapper.class), paramsCaptor.capture());

        String sql = sqlCaptor.getValue();
        assertTrue(sql.contains("SELECT id, start_time FROM mo_process_step_production_result"));
        assertTrue(!sql.contains("start_time >="));

        Object[] params = paramsCaptor.getValue();
        assertEquals("007", params[0]);
        assertEquals(2, params[1]);
        assertEquals(100, params[2]);
        assertEquals(100, params[3]);
    }
}
