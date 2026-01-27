package com.metoak.mes.traceability.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.metoak.mes.traceability.entity.Bom;
import com.metoak.mes.traceability.entity.BomItem;
import com.metoak.mes.traceability.mapper.BomItemMapper;
import com.metoak.mes.traceability.service.IBomItemService;
import com.metoak.mes.traceability.service.IBomService;
import com.metoak.mes.k3Cloud.service.IK3MaterialService;
import com.metoak.mes.traceability.vo.MaterialVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class BomItemServiceImpl extends ServiceImpl<BomItemMapper, BomItem> implements IBomItemService {
    @Autowired
    private BomItemMapper bomItemMapper;

    @Autowired
    private IBomService bomService;

    @Autowired
    private IK3MaterialService k3MaterialService;

    @Override
    public List<MaterialVo> getMaterialVoListByMaterialCode(String materialCode) {
        LambdaQueryWrapper<Bom> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Bom::getMaterialCode, materialCode);
        List<Bom> boms = bomService.list(wrapper);

        List<Long> bomIds = boms.stream()
                .map(Bom::getId)
                .filter(Objects::nonNull)
                .toList();

        if (bomIds.isEmpty()) {
            return Collections.emptyList();
        }

        LambdaQueryWrapper<BomItem> wrapper2 = new LambdaQueryWrapper<>();
        wrapper2.in(BomItem::getMoBomId, bomIds);
        List<BomItem> items = list(wrapper2);

        // ✅ 按 materialCode 去重
        return items.stream()
                .map(item -> {
                    MaterialVo vo = new MaterialVo();
                    vo.setMaterialCode(item.getMaterialCode());
                    vo.setMaterialName(item.getMaterialName());
                    return vo;
                })
                .filter(vo -> vo.getMaterialCode() != null) // 防 null
                .collect(Collectors.toMap(
                        MaterialVo::getMaterialCode,
                        vo -> vo,
                        (existing, replacement) -> existing
                ))
                .values()
                .stream()
                .sorted(Comparator.comparing(MaterialVo::getMaterialCode))
                .toList();

    }

    @Override
    public Boolean syncBomFromK3(String materialCode) throws Exception {
        List<MaterialVo> bomList = k3MaterialService.getBomByMaterialCode(materialCode);
        Map<String, List<MaterialVo>> groupedByVersion = bomList.stream()
                .collect(Collectors.groupingBy(MaterialVo::getVersion));
        for (Map.Entry<String, List<MaterialVo>> entry : groupedByVersion.entrySet()) {
            String version = entry.getKey();
            List<MaterialVo> materials = entry.getValue();
            Long bomId = bomService.getOrCreateBomId(materialCode, version);
            for (MaterialVo vo : materials) {
                LambdaQueryWrapper<BomItem> wrapper = new LambdaQueryWrapper<>();
                wrapper.eq(BomItem::getMoBomId, bomId);
                wrapper.eq(BomItem::getMaterialCode, vo.getMaterialCode());
                List<BomItem> items = list(wrapper);
                if (items.isEmpty()) {
                    BomItem item = new BomItem();
                    item.setMoBomId(bomId);
                    item.setMaterialCode(vo.getMaterialCode());
                    item.setMaterialName(vo.getMaterialName());
                    item.setQuantity(vo.getQuantity());
                    item.setSpecification(vo.getSpecification());
                    item.setMaterialType(parseIntSafe(vo.getMaterialType()));
                    item.setSupplyType(parseIntSafe(vo.getSupplyType()));
                    item.setUnitId(parseIntSafe(vo.getUnitId()));
                    item.setDosageType(parseIntSafe(vo.getDosageType()));
                    item.setFixScrapQty(vo.getFixScrapQty() != null ? BigDecimal.valueOf(vo.getFixScrapQty()) : null);
                    item.setScrapRate(vo.getScrapRate() != null ? BigDecimal.valueOf(vo.getScrapRate()) : null);
                    item.setMemo(vo.getMemo());
                    save(item);
                }
            }
        }
        return true;
    }

    private Integer parseIntSafe(String value) {
        try {
            return value == null || value.isBlank() ? null : Integer.valueOf(value.trim());
        } catch (Exception ignored) {
            return null;
        }
    }

}
