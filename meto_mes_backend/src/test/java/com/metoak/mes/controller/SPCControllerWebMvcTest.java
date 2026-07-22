package com.metoak.mes.controller;

import com.metoak.mes.common.util.FieldExtractor;
import com.metoak.mes.entity.MoWorkstage;
import com.metoak.mes.service.IMoWorkstageService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SPCController.class)
class SPCControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private FieldExtractor fieldExtractor;

    @MockBean
    private IMoWorkstageService moWorkstageService;

    @Test
    @DisplayName("GET /spc/devices 返回 mo_workstage.station_nums")
    void fetchDevicesByStep_returnsStationNums() throws Exception {
        when(moWorkstageService.getByNo("007")).thenReturn(MoWorkstage.builder()
                .stepTypeNo("007")
                .stationNums(List.of(1, 2))
                .build());

        mockMvc.perform(get("/api/mes/v1/spc/devices").param("stepNo", "007"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].key").value("1"))
                .andExpect(jsonPath("$.data[0].label").value("设备 1"))
                .andExpect(jsonPath("$.data[1].key").value("2"));
    }

    @Test
    @DisplayName("GET /spc 透传 device/start/end 参数")
    void fetch_passesDeviceAndTimeParams() throws Exception {
        when(fieldExtractor.getFieldValuesByNo(
                org.mockito.ArgumentMatchers.any(),
                eq("007"),
                eq("003"),
                eq("2025-06-01 00:00:00"),
                eq("2025-06-02 00:00:00"),
                eq(1),
                eq(30)
        )).thenReturn(List.of(1.2, 1.3));

        mockMvc.perform(get("/api/mes/v1/spc")
                        .param("stepNo", "007")
                        .param("field", "003")
                        .param("start", "2025-06-01 00:00:00")
                        .param("end", "2025-06-02 00:00:00")
                        .param("device", "1")
                        .param("limit", "30"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0]").value(1.2));

        verify(fieldExtractor).getFieldValuesByNo(
                org.mockito.ArgumentMatchers.any(),
                eq("007"),
                eq("003"),
                eq("2025-06-01 00:00:00"),
                eq("2025-06-02 00:00:00"),
                eq(1),
                eq(30)
        );
    }
}
