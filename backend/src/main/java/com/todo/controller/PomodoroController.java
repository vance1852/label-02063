package com.todo.controller;

import com.todo.common.PageResult;
import com.todo.common.Result;
import com.todo.dto.PomodoroStartRequest;
import com.todo.dto.PomodoroVO;
import com.todo.dto.TodayStatsVO;
import com.todo.service.PomodoroService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/pomodoros")
@RequiredArgsConstructor
@Tag(name = "番茄钟管理", description = "番茄钟相关接口")
public class PomodoroController {

    private final PomodoroService pomodoroService;

    @PostMapping("/start")
    @Operation(summary = "启动番茄钟")
    public Result<PomodoroVO> startPomodoro(
            @RequestAttribute("userId") String userId,
            @Valid @RequestBody PomodoroStartRequest request) {
        return Result.success(pomodoroService.startPomodoro(userId, request));
    }

    @PostMapping("/{id}/complete")
    @Operation(summary = "完成番茄钟")
    public Result<PomodoroVO> completePomodoro(
            @RequestAttribute("userId") String userId,
            @PathVariable String id) {
        return Result.success(pomodoroService.completePomodoro(userId, id));
    }

    @PostMapping("/{id}/interrupt")
    @Operation(summary = "中断番茄钟")
    public Result<PomodoroVO> interruptPomodoro(
            @RequestAttribute("userId") String userId,
            @PathVariable String id) {
        return Result.success(pomodoroService.interruptPomodoro(userId, id));
    }

    @GetMapping("/history")
    @Operation(summary = "获取番茄钟历史记录")
    public Result<PageResult<PomodoroVO>> getPomodoroHistory(
            @RequestAttribute("userId") String userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate) {
        return Result.success(pomodoroService.getPomodoroHistory(userId, page, size, startDate, endDate));
    }

    @GetMapping("/today-stats")
    @Operation(summary = "获取今日番茄钟统计")
    public Result<TodayStatsVO> getTodayStats(
            @RequestAttribute("userId") String userId) {
        return Result.success(pomodoroService.getTodayStats(userId));
    }
}
