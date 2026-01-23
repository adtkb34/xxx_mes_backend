package com.metoak.mes.k3Cloud.service.impl;

import com.kingdee.bos.webapi.sdk.K3CloudApi;
import com.metoak.mes.k3Cloud.service.IWorkOrderService;
import com.metoak.mes.workOrder.dto.WorkOrderDto;
import com.metoak.mes.common.util.ParseUtil;
import org.springframework.stereotype.Service;


import java.util.ArrayList;
import java.util.List;

@Service
public class WorkOrderServiceImpl implements IWorkOrderService {

    private K3CloudApi api;

    @Override
    public List<WorkOrderDto> listWorkOrder() throws Exception {
        api = new K3CloudApi();
        List<List<Object>> lists = api.executeBillQuery("{\n" +
                "  \"FormId\": \"PRD_MO\",\n" +
                "  \"FieldKeys\": \"FBillNo,FMaterialID.FName,FQty,FPlanStartDate,FPlanFinishDate,FMaterialID.FNumber,FStatus,FCreateDate,FDescription,FTreeEntity_FEntryId, FProductType, FMaterialId.FSpecification, FWorkshopID.FNumber, FUnitID.FNumber, FBomID.FNumber, FPickMtrlStatus, FPriority, FScheduleStatus, FISENABLESCHEDULE, FIsMRP, FIsGenerateOrder\"\n" + 
                "}");
        List<WorkOrderDto> result = new ArrayList<>();

        for (List<Object> item : lists) {
            WorkOrderDto dto = WorkOrderDto.builder()
                    .workOrderCode(String.valueOf(item.get(0)))
                    .materialName(String.valueOf(item.get(1)))
                    .produceCount(ParseUtil.parseInteger(item.get(2)))
                    .plannedStarttime(ParseUtil.parseToLocalDate(item.get(3)))
                    .plannedEndtime(ParseUtil.parseToLocalDate(item.get(4)))
                    .materialCode(String.valueOf(item.get(5)))
                    .orderState(ParseUtil.parseInteger(item.get(6)))
                    .orderDate(ParseUtil.parseToLocalDateTime(item.get(7)))
                    .description(String.valueOf(item.get(8)))
                    .entryId(ParseUtil.parseInteger(item.get(9)))
                    .productType(String.valueOf(item.get(10)))
                    .modelType(String.valueOf(item.get(11)))
                    .workshop(String.valueOf(item.get(12)))
                    .produceUnit(String.valueOf(item.get(13)))
                    .bomVersion(String.valueOf(item.get(14)))
                    .pickMtrlStatus(ParseUtil.parseInteger(item.get(15)))
                    .priority(ParseUtil.parseInteger(item.get(16)))
                    .scheduleState(ParseUtil.parseInteger(item.get(17)))
                    .isEnableSchedule(ParseUtil.parseInteger(item.get(18)))
                    .isMRP(ParseUtil.parseInteger(item.get(19)))
                    .isGenerateOrder(ParseUtil.parseInteger(item.get(20)))
                    .build();

            result.add(dto);
        }

        return result;
    }




}
