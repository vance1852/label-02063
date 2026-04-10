package com.todo.dto;

import lombok.Data;
import java.util.List;

@Data
public class TodayStatsVO {
    private Integer totalCount;
    private Integer completedCount;
    private Integer inProgressCount;
    private Integer notStartedCount;
    private Double completionRate;
    private List<TodoVO> topTodos;
    private String summary;
    private Integer pomodoroCount;
    private Integer totalFocusMinutes;
}
