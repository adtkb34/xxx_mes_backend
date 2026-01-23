package com.metoak.mes.service.impl;

import com.metoak.mes.k3Cloud.service.impl.K3MaterialServiceImpl;
import com.metoak.mes.traceability.entity.MaterialBatch;
import com.metoak.mes.traceability.service.impl.MaterialBatchServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class MaterialBatchSyncTest {

    @Mock
    private K3MaterialServiceImpl k3MaterialService; // 外部依赖

    @Spy
    @InjectMocks
    private MaterialBatchServiceImpl materialBatchService;
    // @Spy + @InjectMocks 同时使用，保证内部 mock 注入生效，同时可以 spy 内部方法

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testSyncMaterialBatchFromK3() throws Exception {
        String materialCode = "M001";

        // 1️⃣ 模拟 K3 返回的批次列表
        List<String> k3Batches = Arrays.asList("B001", "B002", "B003");
        when(k3MaterialService.getBatchesByMaterialCode(materialCode)).thenReturn(k3Batches);

        // 2️⃣ 模拟数据库已有批次
        Set<String> existingBatches = new HashSet<>(Arrays.asList("B001"));
        doReturn(existingBatches).when(materialBatchService).getBatchesByMaterialCode(materialCode);

        // 3️⃣ mock save 方法返回 true（MyBatis-Plus save 非 void 方法）
        doReturn(true).when(materialBatchService).save(any(MaterialBatch.class));

        // 4️⃣ 调用测试方法
        Boolean result = materialBatchService.syncMaterialBatchFromK3(materialCode);

        // 5️⃣ 断言返回值
        assertTrue(result);

        // 6️⃣ 验证方法调用次数
        verify(k3MaterialService, times(1)).getBatchesByMaterialCode(materialCode);
        verify(materialBatchService, times(1)).getBatchesByMaterialCode(materialCode);
        verify(materialBatchService, times(2)).save(any(MaterialBatch.class)); // 插入 B002 和 B003
    }
}