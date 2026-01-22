package com.metoak.mes.packing.controller;

import com.metoak.mes.common.result.Result;
import com.metoak.mes.packing.dto.MoPackingBaseCreateDto;
import com.metoak.mes.packing.service.MoPackingBaseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/mes/v1/packing/base")
@Validated
@Tag(name = "装箱基础信息")
public class MoPackingBaseController {

    @Autowired
    private MoPackingBaseService moPackingBaseService;

    @PostMapping
    @Operation(summary = "保存装箱基础信息")
    public Result<Long> saveBase(@RequestBody @Valid MoPackingBaseCreateDto createDto) {
        return moPackingBaseService.saveBase(createDto);
    }
}
