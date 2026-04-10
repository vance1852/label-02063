package com.todo.controller;

import com.todo.common.PageResult;
import com.todo.common.Result;
import com.todo.dto.PomodoroInterruptRequest;
import com.todo.dto.PomodoroRequest;
import com.todo.dto.PomodoroStatsVO;
import com.todo.dto.PomodoroVO;
import com.todo.interceptor.AuthInterceptor;
import com.todo.service.PomodoroService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;

/**
 * 番茄钟控制器
 */
@Tag(name = "番茄钟管理")
@RestController
@RequestMapping("/api/pomodoros")
@RequiredArgsConstructor
public class PomodoroController {

    private final PomodoroService pomodoroService;

    @Operation(summary = "启动番茄钟")
    @PostMapping
    public Result<PomodoroVO> startPomodoro(HttpServletRequest request,
                                            @Valid @RequestBody PomodoroRequest pomodoroRequest) {
        String userId = (String) request.getAttribute(AuthInterceptor.USER_ID_ATTR);
        return Result.success(pomodoroService.startPomodoro(userId, pomodoroRequest));
    }

    @Operation(summary = "完成番茄钟")
    @PutMapping("/{id}/complete")
    public Result<PomodoroVO> completePomodoro(HttpServletRequest request, @PathVariable String id) {
        String userId = (String) request.getAttribute(AuthInterceptor.USER_ID_ATTR);
        return Result.success(pomodoroService.completePomodoro(userId, id));
    }

    @Operation(summary = "中断番茄钟")
    @PutMapping("/{id}/interrupt")
    public Result<PomodoroVO> interruptPomodoro(HttpServletRequest request,
                                                @PathVariable String id,
                                                @RequestBody PomodoroInterruptRequest interruptRequest) {
        String userId = (String) request.getAttribute(AuthInterceptor.USER_ID_ATTR);
        return Result.success(pomodoroService.interruptPomodoro(userId, id, interruptRequest));
    }

    @Operation(summary = "获取正在运行的番茄钟")
    @GetMapping("/running")
    public Result<PomodoroVO> getRunningPomodoro(HttpServletRequest request) {
        String userId = (String) request.getAttribute(AuthInterceptor.USER_ID_ATTR);
        return Result.success(pomodoroService.getRunningPomodoro(userId));
    }

    @Operation(summary = "获取番茄钟历史记录")
    @GetMapping
    public Result<PageResult<PomodoroVO>> getPomodoroHistory(
            HttpServletRequest request,
            @Parameter(description = "页码") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "开始日期") @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "结束日期") @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        String userId = (String) request.getAttribute(AuthInterceptor.USER_ID_ATTR);
        return Result.success(pomodoroService.getPomodoroHistory(userId, page, size, startDate, endDate));
    }

    @Operation(summary = "获取番茄钟统计")
    @GetMapping("/stats")
    public Result<PomodoroStatsVO> getPomodoroStats(HttpServletRequest request) {
        String userId = (String) request.getAttribute(AuthInterceptor.USER_ID_ATTR);
        return Result.success(pomodoroService.getPomodoroStats(userId));
    }

    @Operation(summary = "获取今日番茄钟统计")
    @GetMapping("/stats/today")
    public Result<PomodoroStatsVO> getTodayStats(HttpServletRequest request) {
        String userId = (String) request.getAttribute(AuthInterceptor.USER_ID_ATTR);
        return Result.success(pomodoroService.getTodayStats(userId));
    }
}
