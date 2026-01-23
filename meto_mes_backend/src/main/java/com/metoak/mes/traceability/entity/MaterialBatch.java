package com.metoak.mes.traceability.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.sql.Timestamp;

@Data
@TableName("mo_material_batch")
public class MaterialBatch {
    @TableId
    private Long id;
    private String materialCode;
    private String batchNo;
    private Timestamp createdAt;
    private Timestamp updatedAt;
}
