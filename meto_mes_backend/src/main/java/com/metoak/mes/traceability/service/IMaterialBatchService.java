package com.metoak.mes.traceability.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.metoak.mes.traceability.entity.MaterialBatch;

import java.util.List;
import java.util.Set;

public interface IMaterialBatchService extends IService<MaterialBatch> {

    Boolean syncMaterialBatchFromK3(String materialCode) throws Exception;
    Set<String> getBatchesByMaterialCode(String materialCode) throws Exception;

}
