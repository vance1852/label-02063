package com.todo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import java.time.LocalDate;
import java.util.List;

@Data
public class TodoRequest {
    @NotBlank(message = "标题不能为空")
    @Size(max = 200, message = "标题最多200字符")
    private String title;
    
    @Size(max = 2000, message = "描述最多2000字符")
    private String description;
    
    private String priority = "MEDIUM";
    
    private LocalDate dueDate;
    
    private List<String> tagIds;
    
    private String repeatType = "NONE";
}
