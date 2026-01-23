package com.metoak.mes.traceability.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.sql.Timestamp;

@Data
@TableName("mo_bom")
public class Bom {
    @TableId
    private Long id;
    private String materialCode;
    private String bomVersion;
    private String remark;
    private Timestamp createdAt;
    private Timestamp updatedAt;
}
