package com.todo.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 番茄钟请求DTO
 */
@Data
public class PomodoroRequest {

    /**
     * 关联的待办ID（可为空）
     */
    private String todoId;

    /**
     * 番茄钟名称/备注（自由番茄钟时使用）
     */
    private String name;

    /**
     * 计划时长（分钟）
     */
    @NotNull(message = "计划时长不能为空")
    private Integer plannedDuration;

    /**
     * 类型: WORK, BREAK
     */
    @NotNull(message = "类型不能为空")
    private String type;
}
