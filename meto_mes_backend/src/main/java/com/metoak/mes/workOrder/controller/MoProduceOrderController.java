package com.metoak.mes.workOrder.controller;

import com.metoak.mes.common.result.Result;
import com.metoak.mes.workOrder.dto.WorkOrderDto;
import com.metoak.mes.k3Cloud.service.impl.WorkOrderServiceImpl;
import com.metoak.mes.workOrder.service.IMoProduceOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * <p>
 * 生产工单信息表 前端控制器
 * </p>
 *
 * @author kevin
 * @since 2025-06-17 18:02:42
 */
@RestController
@RequestMapping("/api/mes/v1/workOrders")
public class MoProduceOrderController {

    @Autowired
    private WorkOrderServiceImpl workOrderService;

    @Autowired
    private IMoProduceOrderService moProduceOrderService;

    /**
     * 从金蝶同步工单数据到本地数据库
     */
    @PostMapping("/sync")
    public Result<Boolean> syncWorkOrdersFromK3() throws Exception {
        return Result.ok(moProduceOrderService.syncWorkOrdersFromK3());
    }

    /**
     * 获取工单数据
     */
    @GetMapping
    public List<WorkOrderDto> getWorkOrders(@RequestParam(required = false) String materialCode) throws Exception {
        return moProduceOrderService.getWorkOrders();
    }
}
