package com.metoak.mes.service.impl;

import com.metoak.mes.dto.ProductionRecordDto;
import com.metoak.mes.dto.TimeCalibrateResult;
import com.metoak.mes.entity.MoProcessStepProductionResult;
import com.metoak.mes.service.IMoProcessStepProductionResultService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.verify;

@SpringBootTest
class ProcessStepProductionRecordsBindingServiceImplTest {

    @InjectMocks
    private ProcessStepProductionRecordsServiceImpl processStepProductionRecordsService;

    @Mock
    private IMoProcessStepProductionResultService moProcessStepProductionResultService;

    @BeforeEach
    void init() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testBinding_success() {
        ProductionRecordDto dto = new ProductionRecordDto();
        dto.setStepType("标定");
        dto.setStepTypeNo("001");
        dto.setErrorNo("0");
        dto.setDeviceNo("0");
        dto.setProductSn("SN123456");
        dto.setProductBatchNo("BATCH001");

        LocalDateTime now = LocalDateTime.of(2026, 1, 21, 10, 0);
        TimeCalibrateResult timeResult = TimeCalibrateResult.builder()
                .startS(now).endS(now).postS(now).build();

        // Spy 被测类内部方法
        ProcessStepProductionRecordsServiceImpl spyService = Mockito.spy(processStepProductionRecordsService);

        Mockito.doReturn(timeResult).when(spyService).updateTimeByPostTime(any(), any(), any());
        Mockito.doReturn(Arrays.asList(1001L, 1002L))
                .when(spyService).add_material_binding(any(), anyLong());

        // 调用方法
        List<Long> result = spyService.binding(dto);

        // 验证 save 调用
        ArgumentCaptor<MoProcessStepProductionResult> captor = ArgumentCaptor.forClass(MoProcessStepProductionResult.class);
        verify(moProcessStepProductionResultService).save(captor.capture());

        MoProcessStepProductionResult savedEntity = captor.getValue();
        assertEquals("SN123456", savedEntity.getProductSn());
        assertEquals("001", savedEntity.getStepTypeNo());
    }
}
