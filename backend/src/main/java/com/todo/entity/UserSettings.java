package com.todo.entity;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

/**
 * 用户设置实体
 */
@Data
@Document(collection = "user_settings")
public class UserSettings {
    @Id
    private String id;

    /**
     * 用户ID
     */
    @Indexed(unique = true)
    private String userId;

    /**
     * 番茄钟工作时长（分钟，默认25）
     */
    private Integer pomodoroWorkDuration = 25;

    /**
     * 番茄钟休息时长（分钟，默认5）
     */
    private Integer pomodoroBreakDuration = 5;

    /**
     * 是否自动开始休息
     */
    private Boolean autoStartBreak = false;

    /**
     * 是否自动开始下一个番茄钟
     */
    private Boolean autoStartNext = false;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
