package com.metoak.mes.traceability.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.metoak.mes.traceability.entity.BomItem;
import com.metoak.mes.traceability.vo.MaterialVo;

import java.util.List;

public interface IBomItemService extends IService<BomItem> {
    List<MaterialVo> getMaterialVoListByMaterialCode(String materialCode);

    Boolean syncBomFromK3(String materialCode) throws Exception;
}
