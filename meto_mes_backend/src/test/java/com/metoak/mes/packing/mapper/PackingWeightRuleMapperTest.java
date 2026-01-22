package com.metoak.mes.packing.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.metoak.mes.packing.entity.PackingWeightRule;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class PackingWeightRuleMapperTest {

    @Autowired
    private PackingWeightRuleMapper packingWeightRuleMapper;

    @Test
    void shouldReturnLatestRuleWhenMultipleInserted() {
        PackingWeightRule rule1 = PackingWeightRule.builder()
                .productCode("P100")
                .specQuantity(5)
                .unitWeight(new BigDecimal("2.5"))
                .tareWeight(new BigDecimal("0.5"))
                .weightTolerance(new BigDecimal("0.2"))
                .build();
        packingWeightRuleMapper.insert(rule1);

        PackingWeightRule rule2 = PackingWeightRule.builder()
                .productCode("P100")
                .specQuantity(10)
                .unitWeight(new BigDecimal("3.0"))
                .tareWeight(new BigDecimal("0.6"))
                .weightTolerance(new BigDecimal("0.25"))
                .build();
        packingWeightRuleMapper.insert(rule2);

        List<PackingWeightRule> rules = packingWeightRuleMapper.selectLatestRules();
        // 断言返回的最新规则 specQuantity=10
        assertTrue(rules.stream().anyMatch(r -> "P100".equals(r.getProductCode()) && r.getSpecQuantity() == 10));
    }
}
