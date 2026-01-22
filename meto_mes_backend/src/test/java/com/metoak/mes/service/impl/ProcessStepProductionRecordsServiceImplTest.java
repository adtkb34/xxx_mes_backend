package com.metoak.mes.service.impl;

import com.metoak.mes.entity.MoProgramRecord;
import com.metoak.mes.service.IMoProgramRecordService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

import static com.metoak.mes.common.util.TimestampUtils.convertToDateTime;
import static org.junit.jupiter.api.Assertions.*;
import com.metoak.mes.service.IMoProcessStepProductionResultService;
import com.metoak.mes.entity.MoProcessStepProductionResult;

import com.metoak.mes.dto.*;

@SpringBootTest
@AutoConfigureMockMvc
class ProcessStepProductionRecordsServiceImplTest {

    @Autowired
    private ProcessStepProductionRecordsServiceImpl processStepProductionRecordsService;

    @Autowired
    private IMoProcessStepProductionResultService moProcessStepProductionResultService;

    @Autowired
    private IMoProgramRecordService moProgramRecordService;

    @Test
    void shouldReturnNowWhenStartTimeIsNull() {
        // Given
        String postTime = String.valueOf(System.currentTimeMillis());

        // When
        LocalDateTime result =
                processStepProductionRecordsService.updateTimeByPostTime(null, postTime);

        // Then
        LocalDateTime now = LocalDateTime.now().withNano(0);
        assertEquals(now, result.withNano(0));
    }

    @Test
    void shouldReturnStartTimeWhenPostTimeIsNull() {
        // Given
        String startTime = String.valueOf(1017427200000L); // 固定时间

        // When
        LocalDateTime result =
                processStepProductionRecordsService.updateTimeByPostTime(startTime, null);

        // Then
        LocalDateTime expected = convertToDateTime(startTime);
        assertEquals(expected, result);
    }

    @Test
    void shouldShiftStartTimeForwardWhenPostTimeIsInPast() {
        // Given
        LocalDateTime now = LocalDateTime.now().withNano(0);
        LocalDateTime post = now.minusMinutes(10);
        LocalDateTime start = now.minusHours(1);

        String postTime = String.valueOf(post.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli());
        String startTime = String.valueOf(start.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli());

        // When
        LocalDateTime result =
                processStepProductionRecordsService.updateTimeByPostTime(startTime, postTime);

        // Then
        LocalDateTime expected = start.plusMinutes(10).withNano(0);
        assertEquals(expected, result.withNano(0));
    }

    @Test
    void shouldShiftStartTimeBackwardWhenPostTimeIsInFuture() {
        // Given
        LocalDateTime now = LocalDateTime.now().withNano(0);
        LocalDateTime post = now.plusMinutes(5);
        LocalDateTime start = now.minusHours(1);

        String postTime = String.valueOf(post.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli());
        String startTime = String.valueOf(start.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli());

        // When
        LocalDateTime result =
                processStepProductionRecordsService.updateTimeByPostTime(startTime, postTime);

        // Then
        LocalDateTime expected = start.minusMinutes(5).withNano(0);
        assertEquals(expected, result.withNano(0));
    }

    @Test
    void updateStartTimeWhenPostTimeIsSame() {
        // Given
        String startTime = String.valueOf(1017427200000L);

        String postTime = String.valueOf(1017427200000L);
        LocalDateTime updatedStartTime = processStepProductionRecordsService.updateTimeByPostTime(startTime, postTime);
        LocalDateTime now = LocalDateTime.now().withNano(0);
        assertEquals(updatedStartTime.withNano(0), now);

    }

    @Test
    void shouldCreateAndSaveProcessStepProductionResultWhenSkipCommonRecordIsZero() {
        ProductionRecordDto dto = new ProductionRecordDto();
        dto.setSkipCommonRecord(0);
        dto.setStepType("stepType");
        dto.setStepTypeNo("stepTypeNo");
        dto.setProductSn("sn123");
        dto.setProductBatchNo("batch001");
        dto.setStartTime(String.valueOf(System.currentTimeMillis()));
        dto.setEndTime(String.valueOf(System.currentTimeMillis()));
        dto.setErrorNo("0");
        dto.setError(null);
        dto.setSoftwareTool("tool");
        dto.setSoftwareToolVersion("v1.0");
        dto.setDeviceNo("1");
        dto.setOperator("op");
        dto.setEngineeringParamsId(100L);
        dto.setFlowParamsId(200L);

        Long id = processStepProductionRecordsService.createAndSaveProcessStepProductionResult(dto);
        assertNotNull(id);
    }

    @Test
    void shouldReturnNullWhenSkipCommonRecordIsNotZero() {
        ProductionRecordDto dto = new ProductionRecordDto();
        dto.setSkipCommonRecord(1);
        Long id = processStepProductionRecordsService.createAndSaveProcessStepProductionResult(dto);
        assertNull(id);
    }


    @Test
    void shouldAddMoProgramRecordAndCheckLatestAttrValues() {
        ProductionRecordDto dto = new ProductionRecordDto();
        dto.setSkipCommonRecord(0);
        dto.setStepType("MoProgramRecord");
        dto.setStepTypeNo("038");
        dto.setProductSn("sn999");
        dto.setProductBatchNo("batch999");
        dto.setStartTime(String.valueOf(System.currentTimeMillis()));
        dto.setEndTime(String.valueOf(System.currentTimeMillis()));
        dto.setErrorNo("0");
        dto.setError(null);
        dto.setSoftwareTool("tool");
        dto.setSoftwareToolVersion("v2.0");
        dto.setDeviceNo("2");
        dto.setOperator("szdev");
        dto.setEngineeringParamsId(101L);
        dto.setFlowParamsId(201L);

        List<AttrKeyValDto> attrKeyVals = new ArrayList<>();
        attrKeyVals.add(AttrKeyValDto.builder().no("001").val("123456").build()); // paramsId
        attrKeyVals.add(AttrKeyValDto.builder().no("002").val("firmwareA").build()); // firmwareName
        attrKeyVals.add(AttrKeyValDto.builder().no("003").val("1").build()); // firmwareType
        attrKeyVals.add(AttrKeyValDto.builder().no("004").val("fwv1.0").build()); // firmwareVersion
        attrKeyVals.add(AttrKeyValDto.builder().no("005").val("2").build()); // snType
        attrKeyVals.add(AttrKeyValDto.builder().no("006").val("wo123").build()); // workOrderId
        attrKeyVals.add(AttrKeyValDto.builder().no("007").val("mat001").build()); // materialCode
        attrKeyVals.add(AttrKeyValDto.builder().no("008").val("sn888").build()); // sn
        attrKeyVals.add(AttrKeyValDto.builder().no("009").val("toolX").build()); // softwareTool
        attrKeyVals.add(AttrKeyValDto.builder().no("010").val("toolXv1").build()); // softwareToolVersion
        attrKeyVals.add(AttrKeyValDto.builder().no("011").val(String.valueOf(System.currentTimeMillis())).build()); // startTime
        attrKeyVals.add(AttrKeyValDto.builder().no("012").val(String.valueOf(System.currentTimeMillis() + 10000)).build()); // endTime
        dto.setAttrKeyVals(attrKeyVals);

        processStepProductionRecordsService.add(dto);

        // 查询最新 MoProgramRecord
        List<MoProgramRecord> list = moProgramRecordService.lambdaQuery()
                .eq(MoProgramRecord::getSn, "sn888")
                .orderByDesc(MoProgramRecord::getId)
                .list();
        assertFalse(list.isEmpty());
        MoProgramRecord latest = list.get(0);
        assertEquals(123456L, latest.getParamsId());
        assertEquals("firmwareA", latest.getFirmwareName());
        assertEquals(Byte.valueOf("1"), latest.getFirmwareType());
        assertEquals("fwv1.0", latest.getFirmwareVersion());
        assertEquals(2, latest.getSnType());
        assertEquals("wo123", latest.getWorkOrderId());
        assertEquals("mat001", latest.getMaterialCode());
        assertEquals("sn888", latest.getSn());
        assertEquals("toolX", latest.getSoftwareTool());
        assertEquals("toolXv1", latest.getSoftwareToolVersion());

    }

}