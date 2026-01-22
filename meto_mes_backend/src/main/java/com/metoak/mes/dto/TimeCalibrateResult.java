package com.metoak.mes.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class TimeCalibrateResult {
    private LocalDateTime startS;
    private LocalDateTime endS;
    private LocalDateTime postS;   // server receive time

    // getters / setters / constructor
}
