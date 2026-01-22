package com.metoak.mes.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.metoak.mes.common.annotate.FieldCodeMapper;
import com.metoak.mes.common.MOException;
import com.metoak.mes.common.dto.SnSequence;
import com.metoak.mes.common.mapping.*;
import com.metoak.mes.common.result.Result;
import com.metoak.mes.common.util.AttrParamHasher;
import com.metoak.mes.common.result.ResultCodeEnum;
import com.metoak.mes.common.util.GroupingUtil;
import com.metoak.mes.common.util.SnParseUtil;
import com.metoak.mes.dto.*;
import com.metoak.mes.entity.*;
import com.metoak.mes.enums.StepMappingEnum;
import com.metoak.mes.params.service.IMoParamsDetailService;
import com.metoak.mes.service.*;
import org.springframework.context.ApplicationContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.lang.reflect.Method;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static com.metoak.mes.common.util.AttrParamHasher.toSortedJsonAndHash;
import static com.metoak.mes.common.util.ProductionRecordValidator.parseIntOrThrow;
import static com.metoak.mes.common.util.SnParseUtil.generateSn;
import static com.metoak.mes.common.util.TimestampUtils.convertToDateTime;


@Service
public class ProcessStepProductionRecordsServiceImpl implements IProcessStepProductionRecordsService {


    @Autowired
    private IMoBeamInfoService moBeamInfoService;

    @Autowired
    private IMoAutoAdjustInfoService moAutoAdjustInfoService;

    @Autowired
    private IMoAutoAdjustSt08Service moAutoAdjustSt08Service;

    @Autowired
    private IMoDeviceStatusService deviceStatusService;

    @Autowired
    private IMoDirtyCheckService moDirtyCheckService;

    @Autowired
    private IUvDispensingService uvDispensingService;

    @Autowired
    private IMoLensAssemblyService moLensAssemblyService;

    @Autowired
    private IMoLensCapFasteningService moLensCapFasteningService;

    @Autowired
    private IMoIrPastingService moIrPastingService;

    @Autowired
    private IMoLensDispensingService moLensDispensingService;

    @Autowired
    private IMoLensBakingService moLensBakingService;

    @Autowired
    private IMoLensMtfCheckingService moLensMtfCheckingService;

    @Autowired
    private IMoMaterialBindingService moMaterialBindingService;

    @Autowired
    private IMoProcessStepProductionResultService moProcessStepProductionResultService;

    @Autowired
    private IMoBeamAppearanceInspectionService moBeamAppearanceInspectionService;

    @Autowired
    private IMoCmosAppearanceInspectionService moCmosAppearanceInspectionService;

    @Autowired
    private IMoScrewTighteningInspectionService screwTighteningInspectionService;

    @Autowired
    private IMoHighTempCuringRecordService highTempCuringRecordService;

    @Autowired
    private IMoAaFinalComprehensiveInspectionService moAaFinalComprehensiveInspectionService;

    @Autowired
    private IMoAfterAaCoatingProcessRecordService moAfterAaCoatingProcessRecordService;

    @Autowired
    private ApplicationContext applicationContext;

    @Autowired
    private IMoProduceOrderService moProduceOrderService;

    @Autowired
    private IMoTagInfoService moTagInfoService;

    @Autowired
    private IMoWorkstageService moWorkstageService;

    @Autowired
    private IMoProcessFlowService moProcessFlowService;

    @Autowired
    private IMoFinalResultService moFinalResultService;

    @Autowired
    private IMoProcessStepYieldService moProcessStepYieldService;

    @Autowired
    private IMoParamsDetailService moParamsDetailService;

    @Override
    public Long add(ProductionRecordDto productionRecordDto) {
        AttrParamHasher.Result sortedJsonAndHash = toSortedJsonAndHash(productionRecordDto.getAttrKeyVals());
        Long param_id = moParamsDetailService.saveParamsWithHash(sortedJsonAndHash.getJson(), sortedJsonAndHash.getHash());
        List<Long> paramSetId = productionRecordDto.getParamSetId();

        if (paramSetId == null) {
            paramSetId = new ArrayList<>();
            productionRecordDto.setParamSetId(paramSetId);
        }
        paramSetId.add(param_id);
        Long moProcessStepProductionResultId = createAndSaveProcessStepProductionResult(productionRecordDto);

        add_material_binding(productionRecordDto, moProcessStepProductionResultId);
        if (StepMappingEnum.AUTO_ADJUST.getCode().equals(productionRecordDto.getStepTypeNo())) add_auto_adjust(productionRecordDto);
        if (List.of(
                StepMappingEnum.FQC_M55H_STEREO.getCode(),
                StepMappingEnum.FQC_M55H.getCode()
        ).contains(productionRecordDto.getStepTypeNo())) add_final_result(productionRecordDto, "FQC");
        if (List.of(
                StepMappingEnum.QC_S316.getCode()
        ).contains(productionRecordDto.getStepTypeNo())) {
            AttrKeyValDto attrKeyValDto = productionRecordDto.getAttrKeyVals().stream()
                    .filter(o -> o.getNo().equals("003"))
                    .findFirst()
                    .orElse(null);
            String checkType = "FQC";
            if (attrKeyValDto != null && attrKeyValDto.getVal().equals("true")) checkType = "OQC";
            add_final_result(productionRecordDto, checkType);
        }
        if (StepMappingEnum.DUAL_TARGET_CALIB.getCode().equals(productionRecordDto.getStepTypeNo())) add_2_mo_calibration(productionRecordDto, moProcessStepProductionResultId);
        if (List.of(
                StepMappingEnum.PLASMA.getCode(),
                StepMappingEnum.MATERIAL_BINDING.getCode()
        ).contains(productionRecordDto.getStepTypeNo())) {
            return 0L;
        }
        save_attr_vals(productionRecordDto, moProcessStepProductionResultId, null, null);
        OutputDto output = productionRecordDto.getOutput();
        if (output != null) save_yield(output, moProcessStepProductionResultId);



        return 0L;
    }

    @Override
    public List<Long> binding(ProductionRecordDto productionRecordDto) {
        List<Long> Ids = new ArrayList<>();
        TimeCalibrateResult timeCalibrateResult = updateTimeByPostTime(productionRecordDto.getStartTime(), productionRecordDto.getEndTime(), productionRecordDto.getPostTime());
        MoProcessStepProductionResult moProcessStepProductionResult = MoProcessStepProductionResult.builder().
                stepType(productionRecordDto.getStepType()).
                stepTypeNo(productionRecordDto.getStepTypeNo()).
                productSn(productionRecordDto.getProductSn()).
                productBatchNo(productionRecordDto.getProductBatchNo()).
                startTime(timeCalibrateResult.getStartS()).
                endTime(timeCalibrateResult.getEndS()).
                postTime(timeCalibrateResult.getPostS()).
                errorCode(Integer.parseInt(productionRecordDto.getErrorNo())).
                ngReason(productionRecordDto.getError()).
                softwareTool(productionRecordDto.getSoftwareTool()).
                softwareToolVersion(productionRecordDto.getSoftwareToolVersion()).
                stationNum(Integer.parseInt(productionRecordDto.getDeviceNo())).
                operator(productionRecordDto.getOperator()).
                build();
        moProcessStepProductionResultService.save(moProcessStepProductionResult);
        Long moProcessStepProductionResultId = moProcessStepProductionResult.getId();

        return add_material_binding(productionRecordDto, moProcessStepProductionResultId);
    }
    public <T> void save_attr_vals(ProductionRecordDto productionRecordDto, Long moProcessStepProductionResultId, T entity_, Class<?> service_) {
        List<AttrKeyValDto> attrKeyVals = productionRecordDto.getAttrKeyVals();
        if (attrKeyVals == null) return;
        GroupingUtil.group(attrKeyVals).forEach(items -> {
            if (productionRecordDto.getStepTypeNo().equals(StepMappingEnum.AFTER_AA_FINAL_COMPREHENSIVE_INSPECTION.getCode())) {
                String imgQualityColors = items.stream().filter(item -> item.getNo().equals("005")).map(AttrKeyValDto::getVal).collect(Collectors.joining(","));
                String imgQualityColorUsls = items.stream().filter(item -> item.getNo().equals("005")).map(AttrKeyValDto::getUsl).collect(Collectors.joining(","));
                items.removeIf(i -> i.getNo().equals("005"));
                items.add(AttrKeyValDto.builder().no("005").val(imgQualityColors).usl(imgQualityColorUsls).build());
            }

            ProcessMappingRegistry.ProcessMapping processMapping = ProcessMappingRegistry.get(productionRecordDto.getStepTypeNo());
            Object entity = null;
            try {
                entity = entity_ != null ? entity_ : processMapping.getEntityClass().getDeclaredConstructor().newInstance();
            } catch (Exception e) {
                e.printStackTrace();
                throw new MOException(e.getMessage(), -1);
            }
            // 设置静态字段（每个 group 相同）
            if (moProcessStepProductionResultId != null) {
                ReflectionMapper.setField(entity, "moProcessStepProductionResultId", moProcessStepProductionResultId.toString());
            }
            CommonAttrMapping.mapDtoFields(entity, productionRecordDto, CommonAttrMapping.FIELD_TO_FIELD);
            CommonAttrMapping.mapDtoFields(entity, items.get(0), CommonAttrMapping.FIELD_TO_FIELD2);
            FieldCodeMapper.applyAttrListToObject(entity, items);
            // 保存
            Object service = service_ != null ? applicationContext.getBean(service_) : applicationContext.getBean(processMapping.getServiceClass());
            Method saveMethod = null;
            try {
                saveMethod = service.getClass().getMethod("save", Object.class);
                saveMethod.invoke(service, entity);
            } catch (Exception e) {
                e.printStackTrace(); // 打印错误信息到控制台
                throw new MOException("", -1);
            }
        });
    }

    Boolean save_yield(OutputDto outputDto, Long moProcessStepProductionResultId) {
        return moProcessStepYieldService.save(MoProcessStepYield.builder()
                .inputNum(outputDto.getInputNum())
                .goodNum(outputDto.getGoodNum())
                .moProcessStepProductionResultId(moProcessStepProductionResultId)
                .build());
    }

    public LocalDateTime updateTimeByPostTime(String startTime, String postTime) {
        LocalDateTime serverCur = LocalDateTime.now();
        if (startTime == null) return serverCur;
        LocalDateTime start = convertToDateTime(startTime);

        if (postTime == null) return start;
        LocalDateTime post = convertToDateTime(postTime);

        Duration diff = Duration.between(post, serverCur);
        return start.plus(diff);
    }

    public TimeCalibrateResult updateTimeByPostTime(
            String startTime,
            String endTime,
            String postTime
    ) {
        LocalDateTime serverCur = LocalDateTime.now();

        // 兜底：没有 startTime，直接按服务器时间
        if (startTime == null || endTime == null) {
            return TimeCalibrateResult
                    .builder()
                    .startS(serverCur)
                    .endS(serverCur)
                    .postS(serverCur)
                    .build();
        }
        LocalDateTime startT = convertToDateTime(startTime); // Ts
        LocalDateTime endT   = convertToDateTime(endTime);   // Te

        // Gw = Te - Ts（业务耗时）
        Duration gW = Duration.between(startT, endT);

        LocalDateTime startS;
        LocalDateTime endS;
        // 服务器记录时间（固定）

        // 情况 1：Tp 为空（完全信服务器）
        if (postTime == null) {
            startS = serverCur.minus(gW);
            endS   = serverCur;
        }
        // 情况 2：Tp 不为空（时间校准）
        else {
            LocalDateTime postT = convertToDateTime(postTime); // Tp

            // Gs = Sc - Tp（工站与服务器时间差）
            Duration gS = Duration.between(postT, serverCur);

            startS = serverCur.minus(gS).minus(gW);
            endS   = serverCur.minus(gS);
        }

        return TimeCalibrateResult
                .builder()
                .startS(startS)
                .endS(endS)
                .postS(serverCur)
                .build();
    }


    public Boolean add_auto_adjust(ProductionRecordDto productionRecordDto) {
        MoAutoAdjustInfo moAutoAdjustInfo = MoAutoAdjustInfo.builder().
                beamSn(productionRecordDto.getProductSn()).
                stationNum(Integer.parseInt(productionRecordDto.getDeviceNo())).
                operationTime(convertToDateTime(productionRecordDto.getEndTime())).
                addTime(convertToDateTime(productionRecordDto.getStartTime())).
                ngReason(productionRecordDto.getError()).
                errorCode(Integer.parseInt(productionRecordDto.getErrorNo())).
                build();
        moAutoAdjustInfoService.save(moAutoAdjustInfo);

        return true;
    }

    public Boolean add_final_result(ProductionRecordDto productionRecordDto, String checkType) {
        MoFinalResult moFinalResult = MoFinalResult.builder().
                cameraSn(productionRecordDto.getProductSn()).
                stationNumber(Integer.parseInt(productionRecordDto.getDeviceNo())).
                operator(productionRecordDto.getOperator()).
                checkType(checkType).
                checkTime(convertToDateTime(productionRecordDto.getStartTime())).
                checkResult(productionRecordDto.getErrorNo() != null && "0".equals(productionRecordDto.getErrorNo())).
                errorCode(Integer.parseInt(productionRecordDto.getErrorNo())).
                build();
        moFinalResultService.save(moFinalResult);

        return true;
    }

    public Boolean add_2_mo_calibration(ProductionRecordDto productionRecordDto, Long moProcessStepProductionResultId) {
        MoCalibration moCalibration = MoCalibration.builder().
                cameraSn(productionRecordDto.getProductSn()).
                stationNumber(Integer.parseInt(productionRecordDto.getDeviceNo())).
                endTime(convertToDateTime(productionRecordDto.getEndTime())).
                startTime(convertToDateTime(productionRecordDto.getStartTime())).
                errorCode(Integer.parseInt(productionRecordDto.getErrorNo())).
                moProcessStepProductionResultId(moProcessStepProductionResultId).
                build();
        save_attr_vals(productionRecordDto, moProcessStepProductionResultId, moCalibration, IMoCalibrationService.class);

        return true;
    }

    public List<Long> add_material_binding(ProductionRecordDto productionRecordDto, Long moProcessStepProductionResultId) {

        List<Long> Ids = new ArrayList<>();

        if (productionRecordDto.getMaterials() != null) {
            productionRecordDto.getMaterials().forEach(item -> {
                String originSn = productionRecordDto.getProductSn(); // 例如 ABC0007

// 1. 拆前缀 + 数字流水号
                generateSn(originSn, productionRecordDto.getCount()).forEach(sn -> {
                    MoMaterialBinding m = MoMaterialBinding.builder()
                            .cameraSn(sn)
                            .cameraBatch(productionRecordDto.getProductBatchNo())
                            .category(item.getCategory())
                            .categoryNo(item.getCategoryNo())
                            .materialBatchNo(item.getBatchNo())
                            .materialSerialNo(item.getSerialNo())
                            .moProcessStepProductionResultId(moProcessStepProductionResultId)
                            .position(item.getPosition())
                            .build();

                    moMaterialBindingService.save(m);
                    Ids.add(m.getId());
                });

            });
        }
        return Ids;
    }

    @Override
    public Boolean executable(ExecutableDto executableDto) {
//        return true;
//        String curStepTypeNo = executableDto.getStepTypeNo();
//        if (List.of(
//                StepMapping.MATERIAL_BINDING
//        ).contains(curStepTypeNo)) {
//            return true;
//        }
//        if (hasCurrentStepBeenCompleted(executableDto)) {
////            ResultCodeEnum.
//            throw new MOException("", -1);
//        }
//        if (!isPreviousStepPassed(executableDto)) {
//            throw new MOException("", -1);
//        }
//
//        String productSn = executableDto.getProductSn();
//        List<String> requiredSysStepTypeNos = fetchRequiredSysStepTypeNos(productSn);
//        List<String> completedSysStepTypeNos = fetchCompletedSuccessSysStepTypeNos(productSn);
//        if (hasStepBeenSkipped(curStepTypeNo, requiredSysStepTypeNos, completedSysStepTypeNos)) {
//            throw new MOException("", -1);
//        }

        return true;
    }

    // 当前工序是否已刚刚成功做过
    public Boolean hasCurrentStepBeenCompleted(ExecutableDto executableDto) {
        LambdaQueryWrapper<MoProcessStepProductionResult> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MoProcessStepProductionResult::getProductSn, executableDto.getProductSn()).
                eq(MoProcessStepProductionResult::getErrorCode, 0).
                orderByDesc(MoProcessStepProductionResult::getId);
        List<MoProcessStepProductionResult> moProcessStepProductionResults = moProcessStepProductionResultService.list(wrapper);
        if (moProcessStepProductionResults.isEmpty()) {
            return false;
        } else return moProcessStepProductionResults.get(0).getStepTypeNo().equals(executableDto.getStepTypeNo());
    }

    // 上一步是否通过
    public Boolean isPreviousStepPassed(ExecutableDto executableDto) {
        LambdaQueryWrapper<MoProcessStepProductionResult> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MoProcessStepProductionResult::getProductSn, executableDto.getProductSn()).
                ne(MoProcessStepProductionResult::getStepTypeNo, executableDto.getStepTypeNo()).
                orderByDesc(MoProcessStepProductionResult::getId);
        List<MoProcessStepProductionResult> moProcessStepProductionResults = moProcessStepProductionResultService.list(wrapper);
        if (moProcessStepProductionResults.isEmpty()) {
            return true;
        } else return moProcessStepProductionResults.get(0).getErrorCode() == 0;

    }

    // 是否有跳过工序
//    public Boolean hasStepBeenSkipped(ExecutableDto executableDto) {
//        String productSn = executableDto.getProductSn();
//        List<String> requiredSysStepTypeNos = fetchRequiredSysStepTypeNos(productSn);
//        List<String> completedSysStepTypeNos = fetchCompletedSuccessSysStepTypeNos(productSn);
//        return hasStepBeenSkipped(executableDto.getStepTypeNo(), requiredSysStepTypeNos, completedSysStepTypeNos);
//    }

    public String fetchWorkOrderNoByProductSn(String productSn) {
        LambdaQueryWrapper<MoTagInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MoTagInfo::getTagSn, productSn);
        List<MoTagInfo> moTagInfos = moTagInfoService.list(wrapper);
        String workOrderNo = null;
        if (moTagInfos.isEmpty()) {
            LambdaQueryWrapper<MoBeamInfo> wrapper1 = new LambdaQueryWrapper<>();
            wrapper1.eq(MoBeamInfo::getBeamSn, productSn);
            List<MoBeamInfo> moBeamInfos = moBeamInfoService.list(wrapper1);
            if (!moBeamInfos.isEmpty()) {
                workOrderNo = moBeamInfos.get(0).getWorkOrderCode();
            }
        } else {
            workOrderNo = moTagInfos.get(0).getWorkOrderCode();
        }

        return workOrderNo;
    }

    public List<MoProcessFlow> fetchProcessFlowNoByWorkOrderNo(String workOrderNo) {
        List<MoProcessFlow> moProcessFlows = new ArrayList<>();
        LambdaQueryWrapper<MoProduceOrder> wrapper2 = new LambdaQueryWrapper<>();
        wrapper2.eq(MoProduceOrder::getWorkOrderCode, workOrderNo);
        List<MoProduceOrder> moProduceOrders = moProduceOrderService.list(wrapper2);
        if (!moProduceOrders.isEmpty()) {
            String flowCode = moProduceOrders.get(0).getFlowCode();
            LambdaQueryWrapper<MoProcessFlow> wrapper3 = new LambdaQueryWrapper<>();
            wrapper3.eq(MoProcessFlow::getProcessCode, flowCode);
            moProcessFlows = moProcessFlowService.list(wrapper3);
        }

        return moProcessFlows;
    }

    public List<String> fetchRequiredSysStepTypeNos(String productSn) {
        String workOrderNo = fetchWorkOrderNoByProductSn(productSn);
        List<MoProcessFlow> moProcessFlows = fetchProcessFlowNoByWorkOrderNo(workOrderNo);
        List<String> sysStepTypeNos = new ArrayList<>();
        moProcessFlows.forEach(item -> {
            LambdaQueryWrapper<MoWorkstage> wrapper4 = new LambdaQueryWrapper<>();
            wrapper4.eq(MoWorkstage::getStageCode, item.getStageCode());
            List<MoWorkstage> moWorkstages = moWorkstageService.list(wrapper4);
            if (!moWorkstages.isEmpty()) {
                MoWorkstage workstage = moWorkstages.get(0);
                String sysStepTypeNo = workstage.getStepTypeNo();
                if (sysStepTypeNo != null) {
                    sysStepTypeNos.add(sysStepTypeNo);
                }
            }
        });

        return sysStepTypeNos;
    }

    public List<String> fetchCompletedSuccessSysStepTypeNos(String productSn) {
        LambdaQueryWrapper<MoProcessStepProductionResult> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MoProcessStepProductionResult::getProductSn, productSn).
                eq(MoProcessStepProductionResult::getErrorCode, 0);
        List<MoProcessStepProductionResult> moProcessStepProductionResults = moProcessStepProductionResultService.list(wrapper);
        ArrayList<String> completedSysStepTypeNos = new ArrayList<>();
        moProcessStepProductionResults.forEach(item -> {
            completedSysStepTypeNos.add(item.getStepTypeNo());
        });

        return completedSysStepTypeNos;
    }

    public Boolean hasStepBeenSkipped(String curStepTypeNo, List<String> requiredSysStepTypeNos, List<String> completedSysStepTypeNos) {
        int i = 0;
        int j = 0;
        for (; i < requiredSysStepTypeNos.size(); i++) {
            for (; j < completedSysStepTypeNos.size(); j++) {
                if (completedSysStepTypeNos.get(j).equals(requiredSysStepTypeNos.get(i))) {
                    j++;
                    break;
                };
            }
            if (j == completedSysStepTypeNos.size()) {
                i++;
                break;
            }
        }

        return requiredSysStepTypeNos.isEmpty() || i >= requiredSysStepTypeNos.size() || requiredSysStepTypeNos.get(i).equals(curStepTypeNo) || !requiredSysStepTypeNos.subList(i, requiredSysStepTypeNos.size()).contains(curStepTypeNo);
    }

    @Override
    public GetProductSnResponseDto fetchProductSn(GetProductSnDto getProductSnDto) {
        LambdaQueryWrapper<MoBeamInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MoBeamInfo::getWorkOrderCode, getProductSnDto.getWorkOrderNo()).
                eq(MoBeamInfo::getIsUsed, 0);

        List<MoBeamInfo> moBeamInfos = moBeamInfoService.list(wrapper);
        if (moBeamInfos.isEmpty()) {
            return null;
        }
        MoBeamInfo moBeamInfo = moBeamInfos.get(0);
        LambdaUpdateWrapper<MoBeamInfo> wrapper2 = new LambdaUpdateWrapper<>();
        wrapper2.eq(MoBeamInfo::getId, moBeamInfo.getId()).set(MoBeamInfo::getIsUsed, 1);
        moBeamInfoService.update(wrapper2);

        return GetProductSnResponseDto.builder().sn(moBeamInfo.getBeamSn()).build();
    }

    @Override
    public Boolean judgement(JudgementDto judgementDto) {
        return true;
    }

    @Override
    public AttrSpecDto fetchAttrSpec(FetchAttrSpecDto fetchAttrSpecDto) {
        return null;
    }

    @Override
    public Boolean device(DeviceStatusDto deviceStatusDto) throws JsonProcessingException {
        MoDeviceStatus moDeviceStatus = new MoDeviceStatus();
        moDeviceStatus.setDeviceNo(deviceStatusDto.getDeviceNo());
        moDeviceStatus.setProductMaterialNo(deviceStatusDto.getProductMaterialNo());
        ObjectMapper objectMapper = new ObjectMapper();
        deviceStatusDto.getAttrKeyVals().forEach(item -> {
            switch (item.getNo()) {
                case DeviceStatusAttrMapping.DEVICE_STATUS -> {
                    moDeviceStatus.setStatus(Integer.parseInt(item.getVal()));
                }
                case DeviceStatusAttrMapping.PRODUCTION_COUNT -> {
                    moDeviceStatus.setProductionCount(Integer.parseInt(item.getVal()));
                }
                case DeviceStatusAttrMapping.DEFECT_COUNT -> {
                    moDeviceStatus.setDefectCount(Integer.parseInt(item.getVal()));
                }
                case DeviceStatusAttrMapping.UPH -> {
                    moDeviceStatus.setUph(Integer.parseInt(item.getVal()));
                }
                case DeviceStatusAttrMapping.OEE -> {
                    moDeviceStatus.setOee(Float.parseFloat(item.getVal()));
                }
            }
        });
        HashMap<String, String> map = new HashMap<>();
        deviceStatusDto.getAttrKeyVals().forEach(item -> {
            map.put(item.getNo(), item.getVal());
        });
        moDeviceStatus.setOthers(objectMapper.writeValueAsString(map));
        deviceStatusService.save(moDeviceStatus);

        return true;
    }

    /**
     * 创建并保存 MoProcessStepProductionResult，如果需要则返回其ID。
     */
    public Long createAndSaveProcessStepProductionResult(ProductionRecordDto productionRecordDto) {

        TimeCalibrateResult timeCalibrateResult = updateTimeByPostTime(productionRecordDto.getStartTime(), productionRecordDto.getEndTime(), productionRecordDto.getPostTime());
        if (productionRecordDto.getSkipCommonRecord() == 0) {
            Gson gson = new Gson();
            MoProcessStepProductionResult moProcessStepProductionResult = MoProcessStepProductionResult.builder()
                    .stepType(productionRecordDto.getStepType())
                    .stepTypeNo(productionRecordDto.getStepTypeNo())
                    .productSn(productionRecordDto.getProductSn())
                    .productBatchNo(productionRecordDto.getProductBatchNo())
                    .startTime(timeCalibrateResult.getStartS())
                    .endTime(timeCalibrateResult.getEndS())
                    .postTime(timeCalibrateResult.getPostS())
                    .errorCode(parseIntOrThrow(productionRecordDto.getErrorNo(), ResultCodeEnum.INVALID_ERROR_NO))
                    .ngReason(productionRecordDto.getError())
                    .softwareTool(productionRecordDto.getSoftwareTool())
                    .softwareToolVersion(productionRecordDto.getSoftwareToolVersion())
                    .stationNum(parseIntOrThrow(productionRecordDto.getDeviceNo(), ResultCodeEnum.INVALID_DEVICE_NO))
                    .operator(productionRecordDto.getOperator())
                    .engineeringParamsId(productionRecordDto.getEngineeringParamsId())
                    .flowParamsId(productionRecordDto.getFlowParamsId())
                    .paramSetId(gson.toJson(productionRecordDto.getParamSetId()))
                    .build();
            moProcessStepProductionResultService.save(moProcessStepProductionResult);
            return moProcessStepProductionResult.getId();
        }
        return null;
    }
}
