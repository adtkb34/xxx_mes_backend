package com.metoak.mes.traceability.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.metoak.mes.k3Cloud.service.IK3MaterialService;
import com.metoak.mes.k3Cloud.vo.BdMaterialVo;
import com.metoak.mes.traceability.entity.MoMaterial;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MoMaterialServiceImplTest {

    @Mock
    private IK3MaterialService k3MaterialService;

    @Spy
    @InjectMocks
    private MoMaterialServiceImpl service;

    @Test
    void should_return_0_when_remote_list_empty() throws Exception {
        when(k3MaterialService.listMaterialsFromBdMaterial()).thenReturn(Collections.emptyList());

        Integer count = service.syncFromBdMaterial();

        assertEquals(0, count);
        verify(service, never()).list(any(LambdaQueryWrapper.class));
        verify(service, never()).saveOrUpdateBatch(anyCollection(), anyInt());
    }

    @Test
    void should_update_existing_by_k3_id() throws Exception {
        MoMaterial existing = new MoMaterial();
        existing.setId(10L);
        existing.setK3Id(1001L);
        existing.setUseOrgNumber("U1");
        existing.setMaterialNumber("M1");

        BdMaterialVo remote = BdMaterialVo.builder()
                .k3Id(1001L)
                .useOrgNumber("U1")
                .materialNumber("M1")
                .materialName("Material-1")
                .build();

        when(k3MaterialService.listMaterialsFromBdMaterial()).thenReturn(List.of(remote));

        doReturn(List.of(existing)).when(service).list(any(LambdaQueryWrapper.class));

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<MoMaterial>> captor = ArgumentCaptor.forClass((Class) List.class);
        doReturn(true).when(service).saveOrUpdateBatch(captor.capture(), eq(500));

        Integer count = service.syncFromBdMaterial();

        assertEquals(1, count);
        List<MoMaterial> saved = captor.getValue();
        assertNotNull(saved);
        assertEquals(1, saved.size());
        assertEquals(10L, saved.get(0).getId());
        assertEquals(1001L, saved.get(0).getK3Id());
        assertEquals("M1", saved.get(0).getMaterialNumber());
        assertEquals("U1", saved.get(0).getUseOrgNumber());
    }

    @Test
    void should_fallback_update_by_use_org_and_material_number_when_k3_id_not_matched() throws Exception {
        MoMaterial existing = new MoMaterial();
        existing.setId(20L);
        existing.setK3Id(null);
        existing.setUseOrgNumber("U2");
        existing.setMaterialNumber("M2");

        BdMaterialVo remote = BdMaterialVo.builder()
                .k3Id(9999L) // not present in local index
                .useOrgNumber("U2")
                .materialNumber("M2")
                .materialName("Material-2")
                .build();

        when(k3MaterialService.listMaterialsFromBdMaterial()).thenReturn(List.of(remote));

        doReturn(List.of(existing)).when(service).list(any(LambdaQueryWrapper.class));

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<MoMaterial>> captor = ArgumentCaptor.forClass((Class) List.class);
        doReturn(true).when(service).saveOrUpdateBatch(captor.capture(), eq(500));

        Integer count = service.syncFromBdMaterial();

        assertEquals(1, count);
        List<MoMaterial> saved = captor.getValue();
        assertNotNull(saved);
        assertEquals(1, saved.size());
        assertEquals(20L, saved.get(0).getId());
        assertEquals(9999L, saved.get(0).getK3Id());
        assertEquals("M2", saved.get(0).getMaterialNumber());
        assertEquals("U2", saved.get(0).getUseOrgNumber());
    }
}
