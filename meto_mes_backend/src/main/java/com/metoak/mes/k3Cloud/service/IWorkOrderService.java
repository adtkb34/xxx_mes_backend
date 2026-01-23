package com.metoak.mes.k3Cloud.service;

import com.metoak.mes.workOrder.dto.WorkOrderDto;

import java.util.List;

public interface IWorkOrderService {
    public List<WorkOrderDto> listWorkOrder() throws Exception;
}
