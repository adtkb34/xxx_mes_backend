package com.metoak.mes.workOrder.entity;

/**
 * 工单状态枚举
 */
public enum OrderState {
    PLANNING(1, "计划"),
    PLAN_CONFIRMED(2, "计划确认"),
    ISSUED(3, "下达"),
    STARTED(4, "开工"),
    COMPLETED(5, "完工"),
    CLOSED(6, "结案"),
    SETTLED(7, "结算");

    private final int code;
    private final String description;

    OrderState(int code, String description) {
        this.code = code;
        this.description = description;
    }

    public int getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public static OrderState fromCode(int code) {
        for (OrderState state : values()) {
            if (state.code == code) {
                return state;
            }
        }
        throw new IllegalArgumentException("Unknown order state code: " + code);
    }
}
