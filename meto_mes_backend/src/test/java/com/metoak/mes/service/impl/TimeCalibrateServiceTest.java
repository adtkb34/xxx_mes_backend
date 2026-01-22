package com.metoak.mes.service.impl;

import com.metoak.mes.dto.TimeCalibrateResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.*;

class TimeCalibrateServiceTest {

    @InjectMocks
    private ProcessStepProductionRecordsServiceImpl service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }
    /**
     * 工具方法：构造时间字符串
     */
    private String t(LocalDateTime time) {
        return time.toString();
    }

    @Test
    void should_return_server_time_when_start_or_end_is_null() {
        TimeCalibrateResult result =
                service.updateTimeByPostTime(null, null, null);

        assertNotNull(result);
        assertNotNull(result.getStartS());
        assertNotNull(result.getEndS());
        assertNotNull(result.getPostS());

        // 三个时间应非常接近（同一时刻）
        Duration diff = Duration.between(result.getStartS(), result.getEndS());
        assertTrue(diff.abs().toMillis() < 10);
    }


    @Test
    void should_calculate_time_by_server_when_postTime_is_null() {
        long nowMillis = System.currentTimeMillis();

        long startMillis = nowMillis - 10_000; // 10 秒前
        long endMillis   = nowMillis - 3_000;  // 3 秒前
        Duration gw = Duration.ofMillis(endMillis - startMillis);

        TimeCalibrateResult result =
                service.updateTimeByPostTime(
                        String.valueOf(startMillis),
                        String.valueOf(endMillis),
                        null
                );

        assertNotNull(result);

        // Se ≈ Sc
        assertTrue(
                Duration.between(result.getEndS(), result.getPostS())
                        .abs().toMillis() < 20
        );

        // Ss ≈ Sc - Gw
        Duration actualGw =
                Duration.between(result.getStartS(), result.getEndS());
        assertEquals(gw.getSeconds(), actualGw.getSeconds());
    }


    @Test
    void should_calibrate_time_when_postTime_exists() {
        long serverNowMillis = System.currentTimeMillis();

        // 工站时间（比服务器慢 5 秒）
        long postMillis  = serverNowMillis - 5_000;  // Tp
        long endMillis   = postMillis - 2_000;       // Te
        long startMillis = endMillis - 8_000;        // Ts

        Duration gw = Duration.ofMillis(endMillis - startMillis);

        // 调用方法
        TimeCalibrateResult result =
                service.updateTimeByPostTime(
                        String.valueOf(startMillis),
                        String.valueOf(endMillis),
                        String.valueOf(postMillis)
                );

        assertNotNull(result);

        // 校准后业务耗时不变
        Duration calibratedGw =
                Duration.between(result.getStartS(), result.getEndS());
        assertEquals(gw.getSeconds(), calibratedGw.getSeconds());

        // endS ≈ serverNow - Gs
        Duration gs =
                Duration.ofMillis(serverNowMillis - postMillis);  // Sc - Tp
        Duration actualGs =
                Duration.between(result.getEndS(),
                        LocalDateTime.ofInstant(
                                Instant.ofEpochMilli(serverNowMillis),
                                ZoneId.systemDefault()
                        ));

        assertTrue(
                Math.abs(gs.getSeconds() - actualGs.getSeconds()) <= 1
        );
    }

    @Test
    void should_correct_8_hour_offset() {
        long serverNowMillis = System.currentTimeMillis();

        // 模拟工站时间比服务器慢 8 小时
        long offsetMillis = 8 * 3600_000; // 8 小时
        long postMillis  = serverNowMillis - offsetMillis; // Tp
        long endMillis   = postMillis - 5_000;            // Te
        long startMillis = endMillis - 10_000;            // Ts

        Duration gw = Duration.ofMillis(endMillis - startMillis);

        // 调用方法
        TimeCalibrateResult result =
                service.updateTimeByPostTime(
                        String.valueOf(startMillis),
                        String.valueOf(endMillis),
                        String.valueOf(postMillis)
                );

        assertNotNull(result);

        // 校准后业务耗时不变
        Duration calibratedGw =
                Duration.between(result.getStartS(), result.getEndS());
        assertEquals(gw.getSeconds(), calibratedGw.getSeconds());

        // endS ≈ serverNow - Gs
        Duration gs = Duration.ofMillis(serverNowMillis - postMillis); // Sc - Tp
        Duration actualGs = Duration.between(
                result.getEndS(),
                LocalDateTime.ofInstant(
                        Instant.ofEpochMilli(serverNowMillis),
                        ZoneId.systemDefault()
                )
        );

        // 允许 1 秒误差
        assertTrue(Math.abs(gs.getSeconds() - actualGs.getSeconds()) <= 1,
                "校准后的 endS 与服务器时间差不正确");
    }

}