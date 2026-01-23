package com.metoak.mes.k3Cloud.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.kingdee.bos.webapi.sdk.K3CloudApi;
import com.metoak.mes.common.MOException;
import com.metoak.mes.common.result.ResultCodeEnum;
import com.metoak.mes.entity.MoMaterialBinding;
import com.metoak.mes.k3Cloud.vo.BdMaterialVo;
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
import java.util.Objects;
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
                .filter(Objects::nonNull)
                .map(item -> String.valueOf(item.get(0)))
                .collect(Collectors.toList());
    }

    @Override
    public List<BdMaterialVo> listMaterialsFromBdMaterial() throws Exception {
        api = new K3CloudApi();

        // NOTE:
        // FieldKeys 依赖金蝶 K3Cloud 的 BD_MATERIAL 字段定义；若你们环境字段名不同，可在这里调整。
        // 目前按“创建组织/使用组织/物料分组/编码/名称/基本信息/重量尺寸/状态”选择了常见字段。
        String fieldKeys = String.join(",",
                // 物料内码ID（用于同步更新）
                "FMaterialId",

                // 组织/分组
                "FCreateOrgId.FNumber",
                "FCreateOrgId.FName",
                "FUseOrgId.FNumber",
                "FUseOrgId.FName",
                "FMaterialGroup.FNumber",
                "FMaterialGroup.FName",

                // 编码/名称/基本信息
                "FNumber",
                "FName",
                "FMnemonicCode",
                "FOldNumber",
                "FBarCode",
                "FDescription",
                "FErpClsID",
                "FCONFIGTYPE",
                "FFeatureItem",
                "FSuite",
                "FSpecification",
                "FBaseUnitId.FName",

                // 重量/尺寸
                "FNetWeight",
                "FGrossWeight",
                "FWeightUnitId.FName",
                "FLength",
                "FWidth",
                "FHeight",
                "FVolume",
                "FVOLUMEUNITID.FName",

                // 状态/其他
                "FDocumentStatus",
                "FForbidStatus"
        );

        List<List<Object>> lists = api.executeBillQuery("{\n" +
                "  \"FormId\": \"BD_MATERIAL\",\n" +
                "  \"FieldKeys\": \"" + fieldKeys + "\"\n" +
                "}"
        );
        return lists.stream()
                .map(row -> BdMaterialVo.builder()
                                                .k3Id(asLong(row, 0))
                                                .createOrgNumber(asString(row, 1))
                                                .createOrgName(asString(row, 2))
                                                .useOrgNumber(asString(row, 3))
                                                .useOrgName(asString(row, 4))
                                                .materialGroupNumber(asString(row, 5))
                                                .materialGroupName(asString(row, 6))
                                                .materialNumber(asString(row, 7))
                                                .materialName(asString(row, 8))
                        // 当前 fieldKeys: FMnemonicCode
                                                .helpCode(asString(row, 9))
                                                .oldMaterialNumber(asString(row, 10))
                                                .barcode(asString(row, 11))
                                                .description(asString(row, 12))

                        // 当前 fieldKeys: FErpClsID / FCONFIGTYPE / FFeatureItem / FSuite
                                                .materialProperty(asString(row, 13))
                                                .configProduction(asString(row, 14))
                                                .featureItemChild(asString(row, 15))
                                                .suite(asString(row, 16))

                                                .specification(asString(row, 17))
                                                .baseUnit(asString(row, 18))

                                                .netWeight(asString(row, 19))
                                                .grossWeight(asString(row, 20))
                                                .weightUnit(asString(row, 21))
                                                .length(asString(row, 22))
                                                .width(asString(row, 23))
                                                .height(asString(row, 24))
                                                .volume(asString(row, 25))

                        // 当前 fieldKeys: FVOLUMEUNITID.FName（如需“尺寸单位”，应改为 FSizeUnitId.FName）
                                                .sizeUnit(asString(row, 26))

                                                .documentStatus(asString(row, 27))
                                                .forbidStatus(asString(row, 28))
                        .build())
                                .collect(Collectors.toList());
    }

        private Long asLong(List<Object> row, int index) {
                if (row == null || index < 0 || index >= row.size()) {
                        return null;
                }
                Object value = row.get(index);
                if (value == null) {
                        return null;
                }
                if (value instanceof Number) {
                        return ((Number) value).longValue();
                }
                try {
                        return Long.parseLong(String.valueOf(value));
                } catch (Exception ignored) {
                        return null;
                }
        }

    private String asString(List<Object> row, int index) {
        if (row == null || index < 0 || index >= row.size()) {
            return null;
        }
        Object value = row.get(index);
        return value == null ? null : String.valueOf(value);
    }

}
