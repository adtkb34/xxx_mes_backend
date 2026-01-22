package com.metoak.mes.params.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.metoak.mes.common.MOException;
import com.metoak.mes.common.result.Result;
import com.metoak.mes.common.result.ResultCodeEnum;
import com.metoak.mes.entity.MoProcessFlow;
import com.metoak.mes.entity.MoProduceOrder;
import com.metoak.mes.entity.MoWorkstage;
import com.metoak.mes.params.dto.ParamDetailCreateDto;
import com.metoak.mes.params.dto.ParamsUploadRequest;
import com.metoak.mes.params.entity.MoParamsBase;
import com.metoak.mes.params.entity.MoParamsDetail;
import com.metoak.mes.params.enums.ParamTypeEnum;
import com.metoak.mes.params.mapper.MoParamsDetailMapper;
import com.metoak.mes.params.service.IMoParamsBaseService;
import com.metoak.mes.params.service.IMoParamsDetailService;
import com.metoak.mes.service.IMoProcessFlowService;
import com.metoak.mes.service.IMoProduceOrderService;
import com.metoak.mes.service.IMoWorkstageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * <p>
 * 参数集详情表 服务实现类
 * </p>
 *
 * @author Qoder
 * @since 2025-11-18
 */
@Service
public class MoParamsDetailServiceImpl extends ServiceImpl<MoParamsDetailMapper, MoParamsDetail> implements IMoParamsDetailService {

    @Autowired
    private IMoParamsBaseService paramsBaseService;

    @Autowired
    private IMoProcessFlowService moProcessFlowService;

    @Autowired
    private IMoWorkstageService moWorkstageService;

    @Autowired
    private IMoProduceOrderService moProduceOrderService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private static final int DEFAULT_INACTIVE_STATUS = 0;

    @Override
    public Result<Long> saveDetail(ParamDetailCreateDto createDto) {
        JsonNode currentParams;
        try {
            currentParams = objectMapper.readTree(createDto.getParams());
        } catch (JsonProcessingException e) {
            return Result.fail(ResultCodeEnum.PARAMS_INVALID_JSON);
        }
        List<MoParamsDetail> detailList = listByBaseId(createDto.getBaseId());
        VersionResult versionResult = determineVersion(detailList, currentParams);

        MoParamsDetail paramsDetail = new MoParamsDetail();
        paramsDetail.setBaseId(createDto.getBaseId());
        paramsDetail.setDescription(createDto.getDescription());
        paramsDetail.setVersionMajor(versionResult.major);
        paramsDetail.setVersionMinor(versionResult.minor);
        paramsDetail.setVersionPatch(versionResult.patch);
        paramsDetail.setParams(createDto.getParams());
        paramsDetail.setIsActive(1);
        paramsDetail.setCreatedAt(LocalDateTime.now());
        paramsDetail.setCreatedBy(createDto.getCreatedBy());
        save(paramsDetail);
        if (bindParamsDetailToTarget(createDto.getBaseId(), paramsDetail.getId()).equals(false)) {
            throw new MOException(ResultCodeEnum.PARAMS_DETAIL_BIND_FAILED);
        }
        return Result.ok(paramsDetail.getId());
    }

    @Override
    public Long saveParamsWithHash(String params, String paramHash) {
        try {
            objectMapper.readTree(params);
        } catch (JsonProcessingException e) {
            throw new MOException(ResultCodeEnum.PARAMS_INVALID_JSON);
        }

        if (StringUtils.hasText(paramHash)) {
            MoParamsDetail existingDetail = lambdaQuery()
                    .eq(MoParamsDetail::getParamHash, paramHash)
                    .one();
            if (existingDetail != null) {
                return existingDetail.getId();
            }
        }

        MoParamsDetail paramsDetail = new MoParamsDetail();
        paramsDetail.setParams(params);
        paramsDetail.setParamHash(paramHash);
        paramsDetail.setIsActive(DEFAULT_INACTIVE_STATUS);
        paramsDetail.setCreatedAt(LocalDateTime.now());
        save(paramsDetail);

        return paramsDetail.getId();
    }

    public List<MoParamsDetail> listByBaseId(Long baseId) {
        return lambdaQuery()
                .eq(MoParamsDetail::getBaseId, baseId)
                .list();
    }


    public Boolean bindParamsDetailToTarget(Long baseId, Long detailId) {
        MoParamsBase base = paramsBaseService.getById(baseId);
        if (base == null || base.getType() == null) {
            return false;
        }

        Integer type = base.getType();

        if (ParamTypeEnum.STEP.getCode().equals(type)) {
            return bindStep(base, detailId);
        }
        if (ParamTypeEnum.FLOW.getCode().equals(type)) {
            return bindFlow(base, detailId);
        }
        if (ParamTypeEnum.WORK_ORDER.getCode().equals(type)) {
            return bindWorkOrder(base, detailId);
        }
        if (ParamTypeEnum.ENGINEERING.getCode().equals(type)) {
            return true;
        }
        return false;
    }

    private Boolean bindStep(MoParamsBase base, Long detailId) {
        UpdateWrapper<MoWorkstage> wrapper = new UpdateWrapper<>();
        wrapper.eq("step_type_no", base.getStepTypeNo())
                .set("params_detail_id", detailId);

        return moWorkstageService.update(wrapper);

    }

    private Boolean bindFlow(MoParamsBase base, Long detailId) {
        UpdateWrapper<MoProcessFlow> wrapper = new UpdateWrapper<>();
        wrapper.eq("process_code", base.getFlowNo())
                .set("params_detail_id", detailId);
        return moProcessFlowService.update(wrapper);
    }

    private Boolean bindWorkOrder(MoParamsBase base, Long detailId) {
        UpdateWrapper<MoProduceOrder> wrapper = new UpdateWrapper<>();
        wrapper.eq("id", base.getOrderId())
                .set("params_detail_id", detailId);
        return moProduceOrderService.update(wrapper);
    }

    @Override
    public Result<Long> uploadParams(ParamsUploadRequest request) {
        JsonNode currentParams;
        try {
            currentParams = objectMapper.readTree(request.getParams());
        } catch (JsonProcessingException e) {
            return Result.fail(ResultCodeEnum.PARAMS_INVALID_JSON);
        }

        MoParamsBase paramsBase = findOrCreateParamsBase(request);

        List<MoParamsDetail> detailList = lambdaQuery()
                .eq(MoParamsDetail::getBaseId, paramsBase.getId())
                .list();

        VersionResult versionResult = determineVersion(detailList, currentParams);

        // 如果存在完全匹配的版本，直接返回现有版本的ID
        if (versionResult.existingDetail != null) {
            return Result.ok(versionResult.existingDetail.getId());
        }

        // 创建新版本记录
        MoParamsDetail newDetail = new MoParamsDetail();
        newDetail.setBaseId(paramsBase.getId());
        newDetail.setDescription(request.getDescription());
        newDetail.setVersionMajor(versionResult.major);
        newDetail.setVersionMinor(versionResult.minor);
        newDetail.setVersionPatch(versionResult.patch);
        newDetail.setParams(request.getParams());
        if (request.getType()== null || request.getType().equals(ParamTypeEnum.ENGINEERING.getCode())) {
            newDetail.setIsActive(1);
        }
        newDetail.setCreatedBy(request.getUsername());
        newDetail.setCreatedAt(LocalDateTime.now());

        save(newDetail);

        // 返回新创建记录的ID
        return Result.ok(newDetail.getId());
    }

    private MoParamsBase findOrCreateParamsBase(ParamsUploadRequest request) {
        MoParamsBase paramsBase = paramsBaseService.getOne(new LambdaQueryWrapper<MoParamsBase>()
                .eq(MoParamsBase::getName, request.getName())
                .eq(request.getType() != null, MoParamsBase::getType, request.getType()));

        if (paramsBase != null) {
            return paramsBase;
        }

        MoParamsBase newBase = new MoParamsBase();
        newBase.setName(request.getName());
        newBase.setType(request.getType());
        newBase.setCreatedBy(request.getUsername());
        newBase.setCreatedAt(LocalDateTime.now());
        paramsBaseService.save(newBase);
        return newBase;
    }

    private VersionResult determineVersion(List<MoParamsDetail> history, JsonNode currentParams) {

        if (history == null || history.isEmpty()) {
            return new VersionResult(1, 0, 0, null);
        }

        // ====== 第 1 层：匹配 major ======
        // 按 major 分组
        Map<Integer, List<MoParamsDetail>> majorGroups = history.stream()
                .collect(Collectors.groupingBy(MoParamsDetail::getVersionMajor));

        int maxMajor = majorGroups.keySet().stream()
                .max(Integer::compareTo)
                .orElse(1);

        // 找出“整个 major 组完全兼容 current”的 major
        List<Integer> compatibleMajors = majorGroups.entrySet().stream()
                .filter(entry ->
                        entry.getValue().stream()
                                .allMatch(item -> containsAllFields(currentParams, parse(item.getParams())))
                )
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        int major;
        if (compatibleMajors.isEmpty()) {
            // 没有 major 完全兼容 → major + 1
            major = maxMajor + 1;
            return new VersionResult(major, 0, 0, null);
        } else {
            // 选择最大号的 major
            major = compatibleMajors.stream()
                    .max(Integer::compareTo)
                    .orElse(maxMajor + 1);
        }


        // ====== 提取此 major 下所有版本 ======
        List<MoParamsDetail> sameMajor = majorGroups.get(major);


        // ====== 第 2 层：匹配 minor ======
        int maxMinor = sameMajor.stream()
                .map(MoParamsDetail::getVersionMinor)
                .max(Integer::compareTo)
                .orElse(0);

        // 判断 history 是否包含 current（按你的最新规则）
        List<MoParamsDetail> compatibleMinor = sameMajor.stream()
                .filter(item -> containsAllFields(parse(item.getParams()), currentParams))
                .collect(Collectors.toList());

        int minor;
        if (compatibleMinor.isEmpty()) {
            minor = maxMinor + 1;
            return new VersionResult(major, minor, 0, null);
        } else {
            minor = compatibleMinor.stream()
                    .map(MoParamsDetail::getVersionMinor)
                    .max(Integer::compareTo)
                    .orElse(0);
        }


        // ====== 第 3 层：匹配 patch ======
        List<MoParamsDetail> sameMinor = sameMajor.stream()
                .filter(x -> x.getVersionMinor() == minor)
                .collect(Collectors.toList());

        int maxPatch = sameMinor.stream()
                .map(MoParamsDetail::getVersionPatch)
                .max(Integer::compareTo)
                .orElse(0);

        for (MoParamsDetail detail : sameMinor) {
            if (jsonEquals(parse(detail.getParams()), currentParams)) {
                return new VersionResult(major, minor, detail.getVersionPatch(), detail);
            }
        }

        return new VersionResult(major, minor, maxPatch + 1, null);
    }

    private boolean jsonEquals(JsonNode a, JsonNode b) {
        if (a == null && b == null) return true;
        if (a == null || b == null) return false;
        return a.equals(b);
    }

    private boolean containsAllFields(JsonNode container, JsonNode containee) {
        if (containee == null || containee.isMissingNode()) return true;

        if (containee.isObject()) {
            if (!container.isObject()) return false;

            Iterator<Map.Entry<String, JsonNode>> fields = containee.fields();
            while (fields.hasNext()) {
                Map.Entry<String, JsonNode> e = fields.next();
                JsonNode child = container.get(e.getKey());

                if (child == null) return false;
                if (!containsAllFields(child, e.getValue())) return false;
            }
            return true;
        }

        if (containee.isArray()) {
            if (!container.isArray()) return false;
            if (containee.size() > container.size()) return false;

            for (int i = 0; i < containee.size(); i++) {
                if (!containsAllFields(container.get(i), containee.get(i))) return false;
            }
            return true;
        }

        return true;
    }

    private JsonNode parse(String json) {
        try {
            return objectMapper.readTree(json);
        } catch (Exception e) {
            return objectMapper.createObjectNode();
        }
    }

    private static class VersionResult {
        private final int major;
        private final int minor;
        private final int patch;
        private final MoParamsDetail existingDetail;

        VersionResult(int major, int minor, int patch, MoParamsDetail existingDetail) {
            this.major = major;
            this.minor = minor;
            this.patch = patch;
            this.existingDetail = existingDetail;
        }
    }
}
