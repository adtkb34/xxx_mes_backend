package com.metoak.mes.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * <p>
 * 工序表
 * </p>
 *
 * @author kevin
 * @since 2025-06-17 18:02:42
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@TableName(value = "mo_workstage", autoResultMap = true)
@ApiModel(value = "MoWorkstage对象", description = "工序表")
public class MoWorkstage implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    private String stageCode;

    private String stepTypeNo;

    private String stageName;

    private String stageDesc;

    private LocalDateTime addTime;

    private Integer showReport;

    private Boolean showPtype;

    private Boolean manualResult;

    @ApiModelProperty("参数集详情ID")
    private Long paramsDetailId;

    @ApiModelProperty("SPC 可选设备编号列表，对应过站表 station_num")
    @TableField(value = "station_nums", typeHandler = JacksonTypeHandler.class)
    private List<Integer> stationNums;

    @Override
    public String toString() {
        return "MoWorkstage{" +
            "id = " + id +
            ", stageCode = " + stageCode +
            ", stageName = " + stageName +
            ", stageDesc = " + stageDesc +
            ", addTime = " + addTime +
            ", showReport = " + showReport +
            ", showPtype = " + showPtype +
            ", manualResult = " + manualResult +
        "}";
    }
}
