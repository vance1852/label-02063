package com.todo.entity;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

/**
 * 番茄钟记录实体
 */
@Data
@Document(collection = "pomodoros")
public class Pomodoro {
    @Id
    private String id;

    /**
     * 关联的待办ID（可为空，表示自由番茄钟）
     */
    private String todoId;

    /**
     * 用户ID
     */
    @Indexed
    private String userId;

    /**
     * 开始时间
     */
    @Indexed
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    private LocalDateTime endTime;

    /**
     * 计划时长（分钟）
     */
    private Integer plannedDuration;

    /**
     * 实际时长（分钟）
     */
    private Integer actualDuration;

    /**
     * 状态: RUNNING, COMPLETED, INTERRUPTED
     */
    @Indexed
    private String status;

    /**
     * 类型: WORK, BREAK
     */
    private String type;

    /**
     * 番茄钟名称/备注（自由番茄钟时使用）
     */
    private String name;

    /**
     * 中断原因（中断时填写）
     */
    private String interruptReason;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
