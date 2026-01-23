package com.metoak.mes.workOrder.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.metoak.mes.k3Cloud.service.IWorkOrderService;
import com.metoak.mes.workOrder.dto.WorkOrderDto;
import com.metoak.mes.workOrder.entity.MoProduceOrder;
import com.metoak.mes.workOrder.entity.OrderState;
import com.metoak.mes.workOrder.mapper.MoProduceOrderMapper;
import com.metoak.mes.workOrder.service.IMoProduceOrderService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 生产工单信息表 服务实现类
 * </p>
 *
 * @author kevin
 * @since 2025-06-17 18:02:42
 */
@Service
public class MoProduceOrderServiceImpl extends ServiceImpl<MoProduceOrderMapper, MoProduceOrder> implements IMoProduceOrderService {

    @Autowired
    private IWorkOrderService workOrderService;

    @Override
    public MoProduceOrder updateOrAddByCode(MoProduceOrder moProduceOrder) {
        List<MoProduceOrder> moProduceOrders = fetchByCode(moProduceOrder.getWorkOrderCode());
        if (!moProduceOrders.isEmpty()) {
            moProduceOrder.setFlowCode(moProduceOrders.get(0).getFlowCode());
            updateByCode(moProduceOrder);
            return moProduceOrder;
        }

        save(moProduceOrder);
        return moProduceOrder;
    }

    public List<MoProduceOrder> fetchByCode(String code) {
        LambdaQueryWrapper<MoProduceOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MoProduceOrder::getWorkOrderCode, code);

        return list(wrapper);
    }

    @Override
    public Boolean updateByCode(MoProduceOrder moProduceOrder) {
        LambdaUpdateWrapper<MoProduceOrder> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(MoProduceOrder::getWorkOrderCode, moProduceOrder.getWorkOrderCode());

        return update(moProduceOrder, wrapper);
    }

    @Override
    public Boolean syncWorkOrdersFromK3() throws Exception {
        List<WorkOrderDto> workOrderDtos = workOrderService.listWorkOrder();
        for (WorkOrderDto dto : workOrderDtos) {
            List<MoProduceOrder> list = new ArrayList<>();
            if (dto.getEntryId() != null) {
                LambdaQueryWrapper<MoProduceOrder> queryWrapper = new LambdaQueryWrapper<>();
                queryWrapper.eq(MoProduceOrder::getWorkOrderCode, dto.getWorkOrderCode());
                queryWrapper.eq(MoProduceOrder::getEntryId, dto.getEntryId());
                list = list(queryWrapper);
            }
            if (list.isEmpty()) {
                LambdaQueryWrapper<MoProduceOrder> queryWrapper = new LambdaQueryWrapper<>();
                queryWrapper.eq(MoProduceOrder::getWorkOrderCode, dto.getWorkOrderCode());
                queryWrapper.eq(MoProduceOrder::getMaterialCode, dto.getMaterialCode());
                list = list(queryWrapper);
            }
            MoProduceOrder newOrder = new MoProduceOrder();
            newOrder.setWorkOrderCode(dto.getWorkOrderCode());
            newOrder.setMaterialCode(dto.getMaterialCode());
            newOrder.setMaterialName(dto.getMaterialName());
            newOrder.setProduceCount(dto.getProduceCount());
            if (dto.getPlannedStarttime() != null) {
                newOrder.setPlannedStarttime(dto.getPlannedStarttime().atStartOfDay());
            }
            if (dto.getPlannedEndtime() != null) {
                newOrder.setPlannedEndtime(dto.getPlannedEndtime().atStartOfDay());
            }
            newOrder.setDescription(dto.getDescription());
            newOrder.setOrderState(dto.getOrderState());
            newOrder.setProductType(dto.getProductType());
            newOrder.setModelType(dto.getModelType());
            newOrder.setWorkshop(dto.getWorkshop());
            newOrder.setProduceUnit(dto.getProduceUnit());
            newOrder.setBomVersion(dto.getBomVersion());
            newOrder.setPickMtrlStatus(dto.getPickMtrlStatus());
            newOrder.setPriority(dto.getPriority());
            newOrder.setScheduleState(dto.getScheduleState() != null ? dto.getScheduleState().toString() : null);
            newOrder.setIsEnableSchedule(dto.getIsEnableSchedule());
            newOrder.setIsMrp(dto.getIsMRP());
            newOrder.setIsGenerateOrder(dto.getIsGenerateOrder());
            newOrder.setEntryId(dto.getEntryId());
            if (!list.isEmpty() && ( list.get(0).getEntryId() == null || (list.get(0).getEntryId() != null && Objects.equals(list.get(0).getEntryId(), dto.getEntryId())))) {
                newOrder.setId(list.get(0).getId());
                updateById(newOrder);
            } else {
                save(newOrder);
            }
        }

        return true;
    }

    @Override
    public List<WorkOrderDto> getWorkOrders() {
        LambdaQueryWrapper<MoProduceOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(MoProduceOrder::getOrderState, List.of(OrderState.ISSUED.getCode(), OrderState.STARTED.getCode()));
        List<MoProduceOrder> list = list(wrapper);
        List<WorkOrderDto> result = list.stream()
                .map(order -> WorkOrderDto.builder()
                        .id(order.getId())
                        .workOrderCode(order.getWorkOrderCode())
                        .orderDate(order.getOrderDate() != null ? order.getOrderDate().atStartOfDay() : null)
                        .materialCode(order.getMaterialCode())
                        .materialName(order.getMaterialName())
                        .completedCount(order.getCompletedCount())
                        .modelType(order.getModelType())
                        .produceCount(order.getProduceCount())
                        .produceUnit(order.getProduceUnit())
                        .plannedStarttime(order.getPlannedStarttime() != null ? order.getPlannedStarttime().toLocalDate() : null)
                        .plannedEndtime(order.getPlannedEndtime() != null ? order.getPlannedEndtime().toLocalDate() : null)
                        .flowCode(order.getFlowCode())
                        .orderState(order.getOrderState())
                        .description(order.getDescription())
                        .productType(order.getProductType())
                        .workshop(order.getWorkshop())
                        .bomVersion(order.getBomVersion())
                        .pickMtrlStatus(order.getPickMtrlStatus())
                        .priority(order.getPriority())
                        .scheduleState(order.getScheduleState() != null ? Integer.parseInt(order.getScheduleState()) : null)
                        .isEnableSchedule(order.getIsEnableSchedule())
                        .isMRP(order.getIsMrp())
                        .isGenerateOrder(order.getIsGenerateOrder())
                        .entryId(order.getEntryId())
                        .build())
                .collect(Collectors.toList());

        // ⭐ 关键：直接倒序

        return result.stream()
                .sorted(Comparator.comparing(WorkOrderDto::getWorkOrderCode).reversed())
                .collect(Collectors.toList());
    }
}
