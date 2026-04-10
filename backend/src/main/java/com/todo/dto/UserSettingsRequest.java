package com.todo.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 用户设置请求DTO
 */
@Data
public class UserSettingsRequest {

    /**
     * 番茄钟工作时长（分钟，默认25）
     */
    @NotNull(message = "工作时长不能为空")
    @Min(value = 1, message = "工作时长至少1分钟")
    @Max(value = 120, message = "工作时长最多120分钟")
    private Integer pomodoroWorkDuration;

    /**
     * 番茄钟休息时长（分钟，默认5）
     */
    @NotNull(message = "休息时长不能为空")
    @Min(value = 1, message = "休息时长至少1分钟")
    @Max(value = 60, message = "休息时长最多60分钟")
    private Integer pomodoroBreakDuration;

    /**
     * 是否自动开始休息
     */
    private Boolean autoStartBreak;

    /**
     * 是否自动开始下一个番茄钟
     */
    private Boolean autoStartNext;
}
