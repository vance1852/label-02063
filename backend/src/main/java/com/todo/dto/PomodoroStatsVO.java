package com.todo.dto;

import lombok.Data;

/**
 * 番茄钟统计视图对象
 */
@Data
public class PomodoroStatsVO {

    /**
     * 今日完成番茄钟数量
     */
    private Integer todayCount;

    /**
     * 今日总专注时长（分钟）
     */
    private Integer todayTotalMinutes;

    /**
     * 本周完成番茄钟数量
     */
    private Integer weekCount;

    /**
     * 本月完成番茄钟数量
     */
    private Integer monthCount;

    /**
     * 总完成番茄钟数量
     */
    private Integer totalCount;

    /**
     * 总专注时长（分钟）
     */
    private Integer totalMinutes;
}
