package com.metoak.mes.controller;

import com.metoak.mes.common.mapping.ProcessMappingRegistry;
import com.metoak.mes.common.result.Result;
import com.metoak.mes.common.util.FieldExtractor;
import com.metoak.mes.dto.OptionDto;
import com.metoak.mes.entity.MoWorkstage;
import com.metoak.mes.enums.StepMappingEnum;
import com.metoak.mes.service.IMoWorkstageService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/api/mes/v1/spc")
public class SPCController {

    @Autowired
    private FieldExtractor fieldExtractor;

    @Autowired
    private IMoWorkstageService moWorkstageService;

    @GetMapping("steps")
    @Operation(summary = "获取工序")
    public Result<List<OptionDto>> fetchSteps() {
        return Result.ok(Arrays.stream(StepMappingEnum.values())
                .map(step -> new OptionDto(step.getCode(), step.getDescription()))
                .collect(Collectors.toList()));
    }

    @GetMapping("attrs")
    @Operation(summary = "通过工序获取属性")
    public Result<List<OptionDto>> fetchAttrsByStep(@RequestParam String stepNo) {
        log.debug("Fetching SPC attrs for stepNo={}", stepNo);
        ProcessMappingRegistry.ProcessMapping processMapping = ProcessMappingRegistry.get(stepNo);
        Class<?> entityClass = processMapping.getEntityClass();
        return Result.ok(FieldExtractor.extractValFields(entityClass));
    }

    @GetMapping("devices")
    @Operation(summary = "通过工序获取 SPC 可选设备编号")
    public Result<List<OptionDto>> fetchDevicesByStep(@RequestParam String stepNo) {
        if (!StringUtils.hasText(stepNo)) {
            return Result.ok(Collections.emptyList());
        }

        MoWorkstage workstage = moWorkstageService.getByNo(stepNo.trim());
        if (workstage == null || CollectionUtils.isEmpty(workstage.getStationNums())) {
            return Result.ok(Collections.emptyList());
        }

        List<OptionDto> devices = new ArrayList<>();
        for (Integer stationNum : workstage.getStationNums()) {
            if (stationNum == null) {
                continue;
            }
            String key = String.valueOf(stationNum);
            devices.add(new OptionDto(key, "设备 " + key));
        }
        return Result.ok(devices);
    }

    @GetMapping
    @Operation(summary = "通过工序获取属性值")
    public Result<List<Object>> fetch(@RequestParam String stepNo,
                                      @RequestParam String field,
                                      @RequestParam(required = false) String start,
                                      @RequestParam(required = false) String end,
                                      @RequestParam(required = false) Integer device,
                                      @RequestParam Integer limit) {
        return Result.ok(fieldExtractor.getFieldValuesByNo(
                ProcessMappingRegistry.get(stepNo),
                stepNo,
                field,
                start,
                end,
                device,
                limit
        ));
    }
}
