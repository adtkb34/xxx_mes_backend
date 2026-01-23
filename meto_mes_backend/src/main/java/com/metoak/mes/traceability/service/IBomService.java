package com.metoak.mes.traceability.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.metoak.mes.traceability.entity.Bom;

public interface IBomService extends IService<Bom> {
    Bom getOrCreateBom(String materialCode, String version);
    Long getOrCreateBomId(String materialCode, String version);
}
