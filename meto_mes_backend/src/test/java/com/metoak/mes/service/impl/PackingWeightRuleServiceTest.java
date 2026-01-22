package com.metoak.mes.service.impl;

import com.metoak.mes.common.result.Result;
import com.metoak.mes.common.result.ResultCodeEnum;
import com.metoak.mes.packing.dto.PackingWeightRuleCreateDto;
import com.metoak.mes.packing.entity.PackingWeightRule;
import com.metoak.mes.packing.mapper.PackingWeightRuleMapper;
import com.metoak.mes.packing.service.impl.PackingWeightRuleServiceImpl;
import com.metoak.mes.packing.vo.PackingWeightRuleVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;

@ExtendWith(MockitoExtension.class)
class PackingWeightRuleServiceTest {

    @InjectMocks
    private PackingWeightRuleServiceImpl service;

    @Mock
    private PackingWeightRuleMapper baseMapper;

    @BeforeEach
    void setUp() {
        // 关键：手动注入 ServiceImpl 父类里的 baseMapper
        ReflectionTestUtils.setField(service, "baseMapper", baseMapper);
    }

    @Test
    void should_list_rules_successfully() {
        PackingWeightRule rule = PackingWeightRule.builder()
                .id(1L)
                .productCode("P001")
                .specQuantity(10)
                .unitWeight(new BigDecimal("1.2"))
                .tareWeight(new BigDecimal("0.3"))
                .weightTolerance(new BigDecimal("0.1"))
                .build();

        doReturn(List.of(rule))
                .when(baseMapper)
                .selectLatestRules();

        Result<List<PackingWeightRuleVO>> result = service.listRules();

        assertEquals(1, result.getData().size());
        assertEquals("P001", result.getData().get(0).getProductCode());
    }

    @Test
    void should_create_rule_successfully() {
        PackingWeightRuleCreateDto dto = new PackingWeightRuleCreateDto();
        dto.setProductCode("P001");
        dto.setSpecQuantity(10);
        dto.setUnitWeight(new BigDecimal("1.2"));
        dto.setTareWeight(new BigDecimal("0.3"));
        dto.setWeightTolerance(new BigDecimal("0.1"));
        dto.setUsername("tester");

        // mock insert 行为：模拟数据库生成 ID
        doAnswer(invocation -> {
            PackingWeightRule r = invocation.getArgument(0, PackingWeightRule.class);
            r.setId(1L);
            return 1; // insert 返回影响行数
        }).when(baseMapper).insert(any(PackingWeightRule.class));

        Result<Long> result = service.createRule(dto);

        assertEquals(1L, (long) result.getData());
    }

    @Test
    void should_get_rule_by_product_code_successfully() {
        PackingWeightRule rule = PackingWeightRule.builder()
                .id(1L)
                .productCode("P001")
                .build();

        doReturn(rule)
                .when(baseMapper)
                .selectOne(any());

        Result<PackingWeightRuleVO> result =
                service.getRuleByProductCode("P001");

        assertEquals("P001", result.getData().getProductCode());
    }

    @Test
    void should_fail_when_rule_not_found() {
        doReturn(null)
                .when(baseMapper)
                .selectOne(any());

        Result<PackingWeightRuleVO> result =
                service.getRuleByProductCode("P001");

        assertEquals(
                ResultCodeEnum.RECORD_NOT_FOUND.getCode(),
                result.getCode()
        );
    }


}
