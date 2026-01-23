package com.metoak.mes.traceability.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.metoak.mes.k3Cloud.service.IK3MaterialService;
import com.metoak.mes.traceability.entity.MaterialBatch;
import com.metoak.mes.traceability.mapper.MaterialBatchMapper;
import com.metoak.mes.traceability.service.IMaterialBatchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class MaterialBatchServiceImpl extends ServiceImpl<MaterialBatchMapper, MaterialBatch> implements IMaterialBatchService {

    @Autowired
    private IK3MaterialService k3MaterialService;

    @Override
    public Boolean syncMaterialBatchFromK3(String materialCode) throws Exception {
        List<String> batches = k3MaterialService.getBatchesByMaterialCode(materialCode);
        Set<String> existingBatchSet = getBatchesByMaterialCode(materialCode);
        List<String> newBatches = batches.stream()
                .filter(b -> !existingBatchSet.contains(b))
                .toList();
        for (String batch : newBatches) {
            MaterialBatch materialBatch = new MaterialBatch();
            materialBatch.setMaterialCode(materialCode);
            materialBatch.setBatchNo(batch);
            save(materialBatch);
        }
        return true;
    }

    @Override
    public Set<String> getBatchesByMaterialCode(String materialCode) {
        LambdaQueryWrapper<MaterialBatch> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MaterialBatch::getMaterialCode, materialCode);
        List<MaterialBatch> list = list(wrapper);
        return list.stream()
                .map(MaterialBatch::getBatchNo)
                .collect(Collectors.toSet());
    }

}
