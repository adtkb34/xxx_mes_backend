package com.metoak.mes.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.metoak.mes.k3Cloud.service.IWorkOrderService;
import com.metoak.mes.k3Cloud.service.impl.WorkOrderServiceImpl;
import com.metoak.mes.workOrder.dto.WorkOrderDto;
import com.metoak.mes.workOrder.entity.MoProduceOrder;
import com.metoak.mes.workOrder.mapper.MoProduceOrderMapper;
import com.metoak.mes.workOrder.service.IMoProduceOrderService;
import com.metoak.mes.workOrder.service.impl.MoProduceOrderServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class WorkOrderSyncLogicTest {

    @Mock
    private IWorkOrderService workOrderService;

    @Mock
    private MoProduceOrderMapper baseMapper;

    @InjectMocks
    @Spy // 使用Spy以便我们可以模拟ServiceImpl中继承自BaseMapper的方法
    private MoProduceOrderServiceImpl syncService;

    @BeforeEach
    void setUp() {
        // 关键一步：手动将 mock 的 baseMapper 注入到 ServiceImpl 内部
        // 这样 Service 里的 save(), list(), updateById() 就都能找到 Mapper 了
        ReflectionTestUtils.setField(syncService, "baseMapper", baseMapper);
    }
    /**
     * 场景1：纯新增
     * 数据库里啥也没有，应该执行 save。
     */
    @Test
    @DisplayName("场景1：数据库无记录，执行Save")
    void testSync_SaveNew() throws Exception {
        // Mock K3数据
        WorkOrderDto dto = createDto("MO001", "MAT01", 1001);
        when(workOrderService.listWorkOrder()).thenReturn(Collections.singletonList(dto));

        // 模拟两次查询都返回空
        doReturn(new ArrayList<>()).when(syncService).list(any(LambdaQueryWrapper.class));

        syncService.syncWorkOrdersFromK3();

        // 验证执行了save
        verify(syncService, times(1)).save(any(MoProduceOrder.class));
        verify(syncService, never()).updateById(any());
    }

    /**
     * 场景2：补全更新
     * 数据库有“工单+料号”，但 entryId 为空，应该执行 updateById 把 ID 补上。
     */
    @Test
    @DisplayName("场景2：补全EntryId，执行Update")
    void testSync_UpdateEntryId() throws Exception {
        WorkOrderDto dto = createDto("MO001", "MAT01", 1001);
        when(workOrderService.listWorkOrder()).thenReturn(Collections.singletonList(dto));

        // 模拟第一遍按EntryId查不到，第二遍按Code+Material查到一条没ID的旧数据
        MoProduceOrder oldRecord = new MoProduceOrder();
        oldRecord.setId(55L);
        oldRecord.setEntryId(null);

        // 第一次调用返回空，第二次返回旧记录
        doReturn(new ArrayList<>()).doReturn(Collections.singletonList(oldRecord))
                .when(syncService).list(any(LambdaQueryWrapper.class));

        syncService.syncWorkOrdersFromK3();

        // 验证更新了主键为55的记录，并补齐了entryId
        verify(syncService).updateById(argThat(o -> o.getId().equals(55L) && o.getEntryId().equals(1001)));
    }

    /**
     * 场景3：精准更新
     * 数据库已有该 entryId，执行 updateById 更新其他属性（如状态）。
     */
    @Test
    @DisplayName("场景3：已有EntryId，更新属性")
    void testSync_UpdateProperties() throws Exception {
        WorkOrderDto dto = createDto("MO001", "MAT01", 1001);
        dto.setOrderState(1); // 状态变更
        when(workOrderService.listWorkOrder()).thenReturn(Collections.singletonList(dto));

        // 模拟按EntryId直接查到记录
        MoProduceOrder existing = new MoProduceOrder();
        existing.setId(66L);
        existing.setEntryId(1001);
        existing.setOrderState(2);

        doReturn(Collections.singletonList(existing)).when(syncService).list(any(LambdaQueryWrapper.class));

        syncService.syncWorkOrdersFromK3();

        // 验证执行了update，且状态更新
        verify(syncService).updateById(argThat(o ->
                o.getId().equals(66L) && Integer.valueOf(1).equals(o.getOrderState())
        ));
    }

    /**
     * 场景4：分流存储
     * 同一个工单有两个相同料号但不同 entryId，应正确识别。
     */
    @Test
    @DisplayName("场景4：一单多行同料号，分流识别")
    void testSync_SeparateEntries() throws Exception {
        // K3返回两个分录
        WorkOrderDto d1 = createDto("MO001", "MAT01", 1001);
        WorkOrderDto d2 = createDto("MO001", "MAT01", 1002);
        List<WorkOrderDto> dtos = new ArrayList<>();
        dtos.add(d1); dtos.add(d2);
        when(workOrderService.listWorkOrder()).thenReturn(dtos);

        // 模拟数据库已存在 1001，但不存在 1002
        MoProduceOrder e1 = new MoProduceOrder();
        e1.setId(101L); e1.setEntryId(1001);

        // 这里需要细化Mock逻辑：
        // 第一次处理d1时：精准查到101L -> 执行update
        // 第二次处理d2时：精准查不到 -> 兜底(Code+Mat)查到101L但entryId不匹配 -> 执行save
        doReturn(Collections.singletonList(e1)) // d1精准查
          .doReturn(new ArrayList<>())         // d2精准查
          .doReturn(Collections.singletonList(e1)) // d2兜底查
          .when(syncService).list(any(LambdaQueryWrapper.class));

        syncService.syncWorkOrdersFromK3();

        verify(syncService, times(1)).updateById(any());
        verify(syncService, times(1)).save(any());
    }

    // 辅助方法
    private WorkOrderDto createDto(String code, String mat, Integer entryId) {
        WorkOrderDto dto = new WorkOrderDto();
        dto.setWorkOrderCode(code);
        dto.setMaterialCode(mat);
        dto.setEntryId(entryId);
        return dto;
    }
}