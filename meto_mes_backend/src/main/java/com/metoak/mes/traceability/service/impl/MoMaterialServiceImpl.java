package com.metoak.mes.traceability.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.metoak.mes.k3Cloud.service.IK3MaterialService;
import com.metoak.mes.k3Cloud.vo.BdMaterialVo;
import com.metoak.mes.traceability.entity.MoMaterial;
import com.metoak.mes.traceability.mapper.MoMaterialMapper;
import com.metoak.mes.traceability.service.IMoMaterialService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class MoMaterialServiceImpl extends ServiceImpl<MoMaterialMapper, MoMaterial> implements IMoMaterialService {

    @Autowired
    private IK3MaterialService k3MaterialService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer syncFromBdMaterial() throws Exception {
        List<BdMaterialVo> remoteList = k3MaterialService.listMaterialsFromBdMaterial();
        if (remoteList == null || remoteList.isEmpty()) {
            return 0;
        }

        // 构建本地记录索引：优先用 K3 内码(k3Id)匹配更新；无 k3Id 的历史数据用(使用组织|物料编码)兜底。
        LambdaQueryWrapper<MoMaterial> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(MoMaterial::getId, MoMaterial::getK3Id, MoMaterial::getUseOrgNumber, MoMaterial::getMaterialNumber);
        List<MoMaterial> existing = list(wrapper);

        Map<Long, Long> k3IdToId = existing.stream()
            .filter(m -> m.getK3Id() != null)
            .collect(Collectors.toMap(
                MoMaterial::getK3Id,
                MoMaterial::getId,
                (a, b) -> a
            ));

        Map<String, Long> keyToId = existing.stream()
                .filter(m -> m.getMaterialNumber() != null)
                .collect(Collectors.toMap(
                        m -> keyOf(m.getUseOrgNumber(), m.getMaterialNumber()),
                        MoMaterial::getId,
                        (a, b) -> a
                ));

        List<MoMaterial> entities = remoteList.stream()
                .filter(v -> v.getMaterialNumber() != null && !v.getMaterialNumber().isBlank())
                .map(v -> {
                    MoMaterial m = new MoMaterial();
                    m.setK3Id(v.getK3Id());
                    m.setCreateOrgNumber(v.getCreateOrgNumber());
                    m.setCreateOrgName(v.getCreateOrgName());
                    m.setUseOrgNumber(v.getUseOrgNumber());
                    m.setUseOrgName(v.getUseOrgName());
                    m.setMaterialGroupNumber(v.getMaterialGroupNumber());
                    m.setMaterialGroupName(v.getMaterialGroupName());
                    m.setMaterialNumber(v.getMaterialNumber());
                    m.setMaterialName(v.getMaterialName());
                    m.setHelpCode(v.getHelpCode());
                    m.setOldMaterialNumber(v.getOldMaterialNumber());
                    m.setBarcode(v.getBarcode());
                    m.setDescription(v.getDescription());
                    m.setMaterialProperty(v.getMaterialProperty());
                    m.setConfigProduction(v.getConfigProduction());
                    m.setFeatureItemChild(v.getFeatureItemChild());
                    m.setSuite(v.getSuite());
                    m.setSpecification(v.getSpecification());
                    m.setBaseUnit(v.getBaseUnit());
                    // 数值类型字段异常处理
                    try { m.setNetWeight(v.getNetWeight() == null ? null : Double.valueOf(v.getNetWeight())); } catch (Exception ignore) {}
                    try { m.setGrossWeight(v.getGrossWeight() == null ? null : Double.valueOf(v.getGrossWeight())); } catch (Exception ignore) {}
                    m.setWeightUnit(v.getWeightUnit());
                    try { m.setLength(v.getLength() == null ? null : Double.valueOf(v.getLength())); } catch (Exception ignore) {}
                    try { m.setWidth(v.getWidth() == null ? null : Double.valueOf(v.getWidth())); } catch (Exception ignore) {}
                    try { m.setHeight(v.getHeight() == null ? null : Double.valueOf(v.getHeight())); } catch (Exception ignore) {}
                    try { m.setVolume(v.getVolume() == null ? null : Double.valueOf(v.getVolume())); } catch (Exception ignore) {}
                    m.setSizeUnit(v.getSizeUnit());
                    m.setDocumentStatus(v.getDocumentStatus());
                    m.setForbidStatus(v.getForbidStatus());
                    m.setForbidReason(v.getForbidReason());
                    m.setMaterialAcknowledgement(v.getMaterialAcknowledgement());
                    m.setAcknowledgementValidTo(v.getAcknowledgementValidTo());
                    m.setMoistureSensitiveLevel(v.getMoistureSensitiveLevel());
                    m.setIsUsed(parseIntSafe(v.getIsUsed()));

                    Long id = null;
                    if (v.getK3Id() != null) {
                        id = k3IdToId.get(v.getK3Id());
                    }
                    if (id == null) {
                        id = keyToId.get(keyOf(v.getUseOrgNumber(), v.getMaterialNumber()));
                    }
                    if (id != null) {
                        m.setId(id);
                    }
                    return m;
                })
                .toList();

        saveOrUpdateBatch(entities, 500);
        return entities.size();
    }

    private String keyOf(String useOrgNumber, String materialNumber) {
        return (useOrgNumber == null ? "" : useOrgNumber.trim()) + "|" + materialNumber.trim();
    }

    private Integer parseIntSafe(String value) {
        try {
            return value == null || value.isBlank() ? null : Integer.valueOf(value.trim());
        } catch (Exception ignored) {
            return null;
        }
    }
}
