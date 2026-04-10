package com.todo.controller;

import com.todo.common.Result;
import com.todo.dto.PomodoroStartRequest;
import com.todo.entity.Pomodoro;
import com.todo.entity.UserSettings;
import com.todo.interceptor.AuthInterceptor;
import com.todo.service.PomodoroService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Tag(name = "番茄钟管理")
@RestController
@RequestMapping("/api/pomodoros")
@RequiredArgsConstructor
public class PomodoroController {

    private final PomodoroService pomodoroService;

    @Operation(summary = "获取用户番茄钟设置")
    @GetMapping("/settings")
    public Result<UserSettings> getSettings(HttpServletRequest request) {
        String userId = (String) request.getAttribute(AuthInterceptor.USER_ID_ATTR);
        return Result.success(pomodoroService.getUserSettings(userId));
    }

    @Operation(summary = "更新番茄钟设置")
    @PutMapping("/settings")
    public Result<UserSettings> updateSettings(HttpServletRequest request,
            @RequestBody Map<String, Integer> body) {
        String userId = (String) request.getAttribute(AuthInterceptor.USER_ID_ATTR);
        Integer workDuration = body.get("workDuration");
        Integer breakDuration = body.get("breakDuration");
        return Result.success(pomodoroService.updateUserSettings(userId, workDuration, breakDuration));
    }

    @Operation(summary = "启动番茄钟")
    @PostMapping("/start")
    public Result<Pomodoro> startPomodoro(HttpServletRequest request,
            @RequestBody PomodoroStartRequest startRequest) {
        String userId = (String) request.getAttribute(AuthInterceptor.USER_ID_ATTR);
        return Result.success(pomodoroService.startPomodoro(userId, startRequest));
    }

    @Operation(summary = "完成番茄钟")
    @PutMapping("/{id}/complete")
    public Result<Pomodoro> completePomodoro(HttpServletRequest request, @PathVariable String id) {
        String userId = (String) request.getAttribute(AuthInterceptor.USER_ID_ATTR);
        return Result.success(pomodoroService.completePomodoro(userId, id));
    }

    @Operation(summary = "中断番茄钟")
    @PutMapping("/{id}/interrupt")
    public Result<Pomodoro> interruptPomodoro(HttpServletRequest request, @PathVariable String id) {
        String userId = (String) request.getAttribute(AuthInterceptor.USER_ID_ATTR);
        return Result.success(pomodoroService.interruptPomodoro(userId, id));
    }

    @Operation(summary = "获取番茄钟详情")
    @GetMapping("/{id}")
    public Result<Pomodoro> getById(HttpServletRequest request, @PathVariable String id) {
        String userId = (String) request.getAttribute(AuthInterceptor.USER_ID_ATTR);
        return Result.success(pomodoroService.getById(userId, id));
    }

    @Operation(summary = "获取番茄钟历史记录")
    @GetMapping("/history")
    public Result<List<Pomodoro>> getHistory(
            HttpServletRequest request,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        String userId = (String) request.getAttribute(AuthInterceptor.USER_ID_ATTR);
        return Result.success(pomodoroService.getPomodoroHistory(userId, startTime, endTime));
    }

    @Operation(summary = "获取今日番茄钟统计")
    @GetMapping("/today-stats")
    public Result<Map<String, Object>> getTodayStats(HttpServletRequest request) {
        String userId = (String) request.getAttribute(AuthInterceptor.USER_ID_ATTR);
        return Result.success(pomodoroService.getTodayStats(userId));
    }
}
