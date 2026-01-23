package com.metoak.mes.traceability.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.metoak.mes.traceability.entity.Bom;
import com.metoak.mes.traceability.entity.BomItem;
import com.metoak.mes.traceability.mapper.BomMapper;
import com.metoak.mes.traceability.service.IBomService;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

@Service
public class BomServiceImpl extends ServiceImpl<BomMapper, Bom> implements IBomService {
    @Override
    public Bom getOrCreateBom(String materialCode, String version) {
        // 1️⃣ 先查
        LambdaQueryWrapper<Bom> wrapper = Wrappers.lambdaQuery(Bom.class)
                .eq(Bom::getMaterialCode, materialCode)
                .eq(Bom::getBomVersion, version)
                .last("limit 1");

        // 1️⃣ 先查
        Bom existing = getOne(wrapper, false);
        if (existing != null) {
            return existing;
        }

        // 2️⃣ 不存在则创建
        Bom bom = new Bom();
        bom.setMaterialCode(materialCode);
        bom.setBomVersion(version);

        try {
            save(bom);
            return bom;
        } catch (DuplicateKeyException e) {
            // 3️⃣ 并发兜底：再查一次
            return getOne(wrapper, false);
        }
    }

    @Override
    public Long getOrCreateBomId(String materialCode, String version) {
        return getOrCreateBom(materialCode, version).getId();
    }
}
