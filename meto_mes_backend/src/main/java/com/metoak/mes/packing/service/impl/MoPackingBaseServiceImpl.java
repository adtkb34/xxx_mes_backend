package com.metoak.mes.packing.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.metoak.mes.common.result.Result;
import com.metoak.mes.packing.dto.MoPackingBaseCreateDto;
import com.metoak.mes.packing.entity.MoPackingBase;
import com.metoak.mes.packing.mapper.MoPackingBaseMapper;
import com.metoak.mes.packing.service.MoPackingBaseService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class MoPackingBaseServiceImpl extends ServiceImpl<MoPackingBaseMapper, MoPackingBase>
        implements MoPackingBaseService {

    @Override
    public Result<Long> saveBase(MoPackingBaseCreateDto createDto) {
        MoPackingBase entity = MoPackingBase.builder()
                .packingCode(createDto.getPackingCode())
                .weightRuleId(createDto.getWeightRuleId())
                .grossWeight(createDto.getGrossWeight())
                .monitorPath(createDto.getMonitorPath())
                .createdBy(createDto.getCreatedBy())
                .createdAt(LocalDateTime.now())
                .build();
        this.save(entity);
        return Result.ok(entity.getId());
    }
}
