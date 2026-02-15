package com.todo.controller;

import com.todo.common.PageResult;
import com.todo.common.Result;
import com.todo.dto.TodoRequest;
import com.todo.dto.TodoVO;
import com.todo.entity.TodoHistory;
import com.todo.interceptor.AuthInterceptor;
import com.todo.service.TodoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

/**
 * 待办控制器
 */
@Tag(name = "待办管理")
@RestController
@RequestMapping("/api/todos")
@RequiredArgsConstructor
public class TodoController {
    
    private final TodoService todoService;
    
    @Operation(summary = "获取待办列表")
    @GetMapping
    public Result<PageResult<TodoVO>> getTodos(
            HttpServletRequest request,
            @Parameter(description = "页码") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "状态筛选") @RequestParam(required = false) String status,
            @Parameter(description = "优先级筛选") @RequestParam(required = false) String priority,
            @Parameter(description = "标签筛选") @RequestParam(required = false) String tagId,
            @Parameter(description = "排序字段") @RequestParam(required = false) String sortBy) {
        String userId = (String) request.getAttribute(AuthInterceptor.USER_ID_ATTR);
        return Result.success(todoService.getTodos(userId, page, size, status, priority, tagId, sortBy));
    }
    
    @Operation(summary = "获取待办详情")
    @GetMapping("/{id}")
    public Result<TodoVO> getTodoById(HttpServletRequest request, @PathVariable String id) {
        String userId = (String) request.getAttribute(AuthInterceptor.USER_ID_ATTR);
        return Result.success(todoService.getTodoById(userId, id));
    }
    
    @Operation(summary = "新增待办")
    @PostMapping
    public Result<TodoVO> createTodo(HttpServletRequest request, 
            @Valid @RequestBody TodoRequest todoRequest) {
        String userId = (String) request.getAttribute(AuthInterceptor.USER_ID_ATTR);
        return Result.success(todoService.createTodo(userId, todoRequest));
    }
    
    @Operation(summary = "更新待办")
    @PutMapping("/{id}")
    public Result<TodoVO> updateTodo(HttpServletRequest request, 
            @PathVariable String id, 
            @Valid @RequestBody TodoRequest todoRequest) {
        String userId = (String) request.getAttribute(AuthInterceptor.USER_ID_ATTR);
        return Result.success(todoService.updateTodo(userId, id, todoRequest));
    }
    
    @Operation(summary = "更新待办状态")
    @PutMapping("/{id}/status")
    public Result<TodoVO> updateStatus(HttpServletRequest request, 
            @PathVariable String id, 
            @RequestBody Map<String, String> body) {
        String userId = (String) request.getAttribute(AuthInterceptor.USER_ID_ATTR);
        return Result.success(todoService.updateStatus(userId, id, body.get("status")));
    }
    
    @Operation(summary = "删除待办(软删除)")
    @DeleteMapping("/{id}")
    public Result<Void> deleteTodo(HttpServletRequest request, @PathVariable String id) {
        String userId = (String) request.getAttribute(AuthInterceptor.USER_ID_ATTR);
        todoService.deleteTodo(userId, id);
        return Result.success();
    }
    
    @Operation(summary = "获取回收站列表")
    @GetMapping("/trash")
    public Result<PageResult<TodoVO>> getTrash(
            HttpServletRequest request,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        String userId = (String) request.getAttribute(AuthInterceptor.USER_ID_ATTR);
        return Result.success(todoService.getTrash(userId, page, size));
    }
    
    @Operation(summary = "恢复待办")
    @PutMapping("/{id}/restore")
    public Result<TodoVO> restoreTodo(HttpServletRequest request, @PathVariable String id) {
        String userId = (String) request.getAttribute(AuthInterceptor.USER_ID_ATTR);
        return Result.success(todoService.restoreTodo(userId, id));
    }
    
    @Operation(summary = "彻底删除待办")
    @DeleteMapping("/{id}/permanent")
    public Result<Void> permanentDelete(HttpServletRequest request, @PathVariable String id) {
        String userId = (String) request.getAttribute(AuthInterceptor.USER_ID_ATTR);
        todoService.permanentDelete(userId, id);
        return Result.success();
    }
    
    @Operation(summary = "清空回收站")
    @DeleteMapping("/trash/clear")
    public Result<Void> clearTrash(HttpServletRequest request) {
        String userId = (String) request.getAttribute(AuthInterceptor.USER_ID_ATTR);
        todoService.clearTrash(userId);
        return Result.success();
    }
    
    @Operation(summary = "批量恢复回收站")
    @PutMapping("/trash/restore-all")
    public Result<Void> restoreAllTrash(HttpServletRequest request) {
        String userId = (String) request.getAttribute(AuthInterceptor.USER_ID_ATTR);
        todoService.restoreAllTrash(userId);
        return Result.success();
    }
    
    @Operation(summary = "获取状态历史")
    @GetMapping("/{id}/history")
    public Result<List<TodoHistory>> getHistory(HttpServletRequest request, @PathVariable String id) {
        String userId = (String) request.getAttribute(AuthInterceptor.USER_ID_ATTR);
        return Result.success(todoService.getHistory(userId, id));
    }
    
    @Operation(summary = "获取即将到期的待办")
    @GetMapping("/due-soon")
    public Result<List<TodoVO>> getDueSoonTodos(HttpServletRequest request) {
        String userId = (String) request.getAttribute(AuthInterceptor.USER_ID_ATTR);
        return Result.success(todoService.getDueSoonTodos(userId));
    }
}
