package com.metoak.mes.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.metoak.mes.k3Cloud.service.impl.K3MaterialServiceImpl;
import com.metoak.mes.traceability.entity.BomItem;
import com.metoak.mes.traceability.mapper.BomItemMapper;
import com.metoak.mes.traceability.service.impl.BomItemServiceImpl;
import com.metoak.mes.traceability.service.impl.BomServiceImpl;
import com.metoak.mes.traceability.vo.MaterialVo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class BomSyncTest {

    @Mock
    private K3MaterialServiceImpl k3MaterialService;
    @Mock
    private BomServiceImpl bomService;
    @Mock
    private BomItemMapper baseMapper; // 用于 ServiceImpl 底层

    @InjectMocks
    private BomItemServiceImpl bomSyncService;

    @Mock
    private BomItemMapper bomItemMapper; // 如果你是 MyBatis-Plus，可以 mock list() / save()

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        // 注入 baseMapper
        ReflectionTestUtils.setField(bomSyncService, "baseMapper", bomItemMapper);
    }


    @Test
    void testSyncBomFromK3() throws Exception {
        String materialCode = "M001";

        // 1️⃣ 准备 mock BOM 列表
        MaterialVo vo1 = new MaterialVo();
        vo1.setMaterialCode("M001-01");
        vo1.setMaterialName("Part A");
        vo1.setQuantity(10);
        vo1.setVersion("v1");

        MaterialVo vo2 = new MaterialVo();
        vo2.setMaterialCode("M001-02");
        vo2.setMaterialName("Part B");
        vo2.setQuantity(5);
        vo2.setVersion("v1");

        List<MaterialVo> bomList = Arrays.asList(vo1, vo2);

        when(k3MaterialService.getBomByMaterialCode(materialCode)).thenReturn(bomList);

        // 2️⃣ mock bomService
        when(bomService.getOrCreateBomId(materialCode, "v1")).thenReturn(100L);

        // 3️⃣ mock list() 返回空列表，表示数据库不存在
        when(bomItemMapper.selectList(any())).thenReturn(Arrays.asList()); // 或 Collections.emptyList()

        // 4️⃣ mock save() 返回 true
        when(bomItemMapper.insert(any())).thenReturn(1);

        // 5️⃣ 调用方法
        Boolean result = bomSyncService.syncBomFromK3(materialCode);

        // 6️⃣ 断言返回值
        assertTrue(result);

        // 7️⃣ 验证方法调用
        verify(k3MaterialService, times(1)).getBomByMaterialCode(materialCode);
        verify(bomService, times(1)).getOrCreateBomId(materialCode, "v1");
        verify(bomItemMapper, times(2)).insert(any()); // 两条 BOMItem 被插入
    }
}