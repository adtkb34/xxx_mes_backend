package com.metoak.mes.k3Cloud.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.kingdee.bos.webapi.sdk.K3CloudApi;
import com.metoak.mes.common.MOException;
import com.metoak.mes.common.result.ResultCodeEnum;
import com.metoak.mes.entity.MoMaterialBinding;
import com.metoak.mes.k3Cloud.service.IK3MaterialService;
import com.metoak.mes.mapper.MoMaterialBindingMapper;
import com.metoak.mes.service.IMoMaterialBindingService;
import com.metoak.mes.traceability.vo.MaterialBindVo;
import com.metoak.mes.traceability.vo.MaterialVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Service
public class K3MaterialServiceImpl implements IK3MaterialService {

    private K3CloudApi api;

    @Autowired
    private IMoMaterialBindingService moMaterialBindingService;

    @Autowired
    private MoMaterialBindingMapper moMaterialBindingMapper;

    @Override
    public List<MaterialVo> listMaterialsFromWorkOrder() throws Exception {
        api = new K3CloudApi();
        List<List<Object>> lists = api.executeBillQuery("{\n" +
                "  \"FormId\": \"PRD_MO\",\n" +
                "  \"FieldKeys\": \"FMaterialID.FNumber,FMaterialID.FName\",\n" +
                "}"
        );
        Map<String, MaterialVo> materialMap = lists.stream()
                .collect(Collectors.toMap(
                        item -> (String) item.get(0),  // key: materialCode
                        item -> MaterialVo.builder()
                                .materialCode((String) item.get(0))
                                .materialName((String) item.get(1))
                                .build(),
                        (existing, replacement) -> existing  // 去重策略
                ));

        return new ArrayList<>(materialMap.values());
    }

    @Override
    public List<MaterialVo> getBomByMaterialCode(String materialCode) throws Exception {
        api = new K3CloudApi();
        List<List<Object>> lists = api.executeBillQuery("{\n" +
                "  \"FormId\": \"ENG_BOM\",\n" +
                "  \"FieldKeys\": \"FNumber, FMATERIALIDCHILD.Fnumber, FMATERIALIDCHILD.Fname, FQty, FForbidStatus, FMATERIALIDCHILD.FSPECIFICATION, FMaterialType, FSupplyType, FUnitID, FDOSAGETYPE, FFIXSCRAPQTY, FSCRAPRATE, FChildSupplyOrgId, FBOMID, FMEMO\",\n" +
                "  \"FilterString\": \"FMaterialId.Fnumber='" + materialCode + "'\",\n" +
                "}"
        );
        System.out.println(lists);
        Map<String, MaterialVo> materialMap = lists.stream()
                .filter(item -> item != null && item.size() >= 15) // 安全检查
                .collect(Collectors.toMap(
                        item -> (String) item.get(1),  // key: materialCode
                        item -> MaterialVo.builder()
                                .version(String.valueOf(item.get(0)))
                                .materialCode(String.valueOf(item.get(1)))
                                .materialName(String.valueOf(item.get(2)))
                                .quantity(item.get(3) != null ? ((Number) item.get(3)).intValue() : null)
                                .forbidStatus(String.valueOf(item.get(4)))
                                .specification(String.valueOf(item.get(5)))
                                .materialType(String.valueOf(item.get(6)))
                                .supplyType(String.valueOf(item.get(7)))
                                .unitId(String.valueOf(item.get(8)))
                                .dosageType(String.valueOf(item.get(9)))
                                .fixScrapQty(item.get(10) != null ? ((Number) item.get(10)).doubleValue() : null)
                                .scrapRate(item.get(11) != null ? ((Number) item.get(11)).doubleValue() : null)
                                .childSupplyOrgId(String.valueOf(item.get(12)))
                                .bomId(String.valueOf(item.get(13)))
                                .memo(String.valueOf(item.get(14)))
                                .build(),
                        (existing, replacement) -> existing
                ));
        return new ArrayList<>(materialMap.values());
    }

    @Override
    public List<String> getBatchesByMaterialCode(String materialCode) throws Exception {
        api = new K3CloudApi();
        List<List<Object>> lists = api.executeBillQuery("{\n" +
                "  \"FormId\": \"BD_BatchMainFile\",\n" +
                "  \"FieldKeys\": \"FNumber\",\n" +
                "  \"FilterString\": \"FMaterialId.FNumber='" + materialCode + "'\",\n" +
                "}"
        );
        return lists.stream()
                .map(item -> String.valueOf(item.get(0)))
                .toList();
    }

}
