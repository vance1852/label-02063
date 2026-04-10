package com.todo.entity;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

@Data
@Document(collection = "pomodoros")
@CompoundIndexes({
    @CompoundIndex(name = "user_startTime_idx", def = "{'userId': 1, 'startTime': -1}")
})
public class Pomodoro {
    @Id
    private String id;

    private String todoId;

    @Indexed
    private String userId;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private Integer workDuration;

    private Integer actualDuration;

    @Indexed
    private String status;

    private String type;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
