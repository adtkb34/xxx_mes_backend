package com.metoak.mes.workOrder.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderDto {

    @JsonProperty("id")
    private Long id;

    /** 工单号 */
    @JsonProperty("work_order_code")
    private String workOrderCode;

    /** 工单日期 */
    @JsonProperty("order_date")
    private LocalDateTime orderDate;

    /** 物料编码 */
    @JsonProperty("material_code")
    private String materialCode;

    /** 物料名称 */
    @JsonProperty("material_name")
    private String materialName;

    /** 已完成数量 */
    @JsonProperty("completed_count")
    private Integer completedCount;

    /** 机型 / 型号 */
    @JsonProperty("model_type")
    private String modelType;

    /** 生产数量 */
    @JsonProperty("produce_count")
    private Integer produceCount;

    /** 生产单位 */
    @JsonProperty("produce_unit")
    private String produceUnit;

    /** 计划开始时间 */
    @JsonProperty("planned_starttime")
    private LocalDate plannedStarttime;

    /** 计划结束时间 */
    @JsonProperty("planned_endtime")
    private LocalDate plannedEndtime;

    /** 工艺流程编码 */
    @JsonProperty("flow_code")
    private String flowCode;

    /** 订单状态 */
    @JsonProperty("order_state")
    private Integer orderState;

    /** 备注 */
    @JsonProperty("description")
    private String description;

    /** 条目ID */
    @JsonProperty("entry_id")
    private Integer entryId;

    /** 产品类型 */
    @JsonProperty("product_type")
    private String productType;

    /** 生产车间 */
    @JsonProperty("workshop")
    private String workshop;

    /** BOM版本 */
    @JsonProperty("bom_version")
    private String bomVersion;

    /** 领料状态 */
    @JsonProperty("pick_mtrl_status")
    private Integer pickMtrlStatus;

    /** 优先级 */
    @JsonProperty("priority")
    private Integer priority;

    /** 排产状态 */
    @JsonProperty("schedule_state")
    private Integer scheduleState;

    /** 是否启用排产 */
    @JsonProperty("is_enable_schedule")
    private Integer isEnableSchedule;

    /** 是否MRP */
    @JsonProperty("is_mrp")
    private Integer isMRP;

    /** 是否生成订单 */
    @JsonProperty("is_generate_order")
    private Integer isGenerateOrder;
}