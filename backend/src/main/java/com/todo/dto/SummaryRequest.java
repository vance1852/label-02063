package com.todo.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;
import java.time.LocalDate;

@Data
public class SummaryRequest {
    private LocalDate summaryDate;
    
    @Size(max = 500, message = "小结最多500字符")
    private String summary;
}
