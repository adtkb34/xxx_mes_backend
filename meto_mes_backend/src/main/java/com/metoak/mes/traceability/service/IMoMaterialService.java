package com.metoak.mes.traceability.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.metoak.mes.traceability.entity.MoMaterial;

public interface IMoMaterialService extends IService<MoMaterial> {

    Integer syncFromBdMaterial() throws Exception;
}
