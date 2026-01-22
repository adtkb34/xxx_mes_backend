package com.metoak.mes.packing.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.metoak.mes.common.result.Result;
import com.metoak.mes.packing.dto.MoPackingBaseCreateDto;
import com.metoak.mes.packing.entity.MoPackingBase;

public interface MoPackingBaseService extends IService<MoPackingBase> {

    Result<Long> saveBase(MoPackingBaseCreateDto createDto);
}
