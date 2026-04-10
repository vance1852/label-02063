package com.todo.dto;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 用户设置视图对象
 */
@Data
public class UserSettingsVO {
    private String id;
    private String userId;
    private Integer pomodoroWorkDuration;
    private Integer pomodoroBreakDuration;
    private Boolean autoStartBreak;
    private Boolean autoStartNext;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
