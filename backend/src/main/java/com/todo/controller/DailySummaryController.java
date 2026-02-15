package com.todo.controller;

import com.todo.common.Result;
import com.todo.dto.SummaryRequest;
import com.todo.dto.TodayStatsVO;
import com.todo.dto.TrendVO;
import com.todo.entity.DailySummary;
import com.todo.interceptor.AuthInterceptor;
import com.todo.service.DailySummaryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

/**
 * 每日小计控制器
 */
@Tag(name = "每日小计")
@RestController
@RequestMapping("/api/summaries")
@RequiredArgsConstructor
public class DailySummaryController {
    
    private final DailySummaryService summaryService;
    
    @Operation(summary = "获取今日统计")
    @GetMapping("/today")
    public Result<TodayStatsVO> getTodayStats(HttpServletRequest request) {
        String userId = (String) request.getAttribute(AuthInterceptor.USER_ID_ATTR);
        return Result.success(summaryService.getTodayStats(userId));
    }
    
    @Operation(summary = "获取趋势数据")
    @GetMapping("/trend")
    public Result<TrendVO> getTrend(
            HttpServletRequest request,
            @Parameter(description = "类型: week/month") @RequestParam(defaultValue = "week") String type) {
        String userId = (String) request.getAttribute(AuthInterceptor.USER_ID_ATTR);
        return Result.success(summaryService.getTrend(userId, type));
    }
    
    @Operation(summary = "获取小计列表")
    @GetMapping
    public Result<List<DailySummary>> getSummaries(
            HttpServletRequest request,
            @Parameter(description = "开始日期") 
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "结束日期") 
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        String userId = (String) request.getAttribute(AuthInterceptor.USER_ID_ATTR);
        return Result.success(summaryService.getSummaries(userId, startDate, endDate));
    }
    
    @Operation(summary = "保存每日小结")
    @PostMapping
    public Result<DailySummary> saveSummary(HttpServletRequest request, 
            @Valid @RequestBody SummaryRequest summaryRequest) {
        String userId = (String) request.getAttribute(AuthInterceptor.USER_ID_ATTR);
        return Result.success(summaryService.saveSummary(userId, summaryRequest));
    }
    
    @Operation(summary = "更新小结")
    @PutMapping("/{id}")
    public Result<DailySummary> updateSummary(HttpServletRequest request, 
            @PathVariable String id, 
            @Valid @RequestBody SummaryRequest summaryRequest) {
        String userId = (String) request.getAttribute(AuthInterceptor.USER_ID_ATTR);
        return Result.success(summaryService.updateSummary(userId, id, summaryRequest));
    }
    
    @Operation(summary = "删除小结")
    @DeleteMapping("/{id}")
    public Result<Void> deleteSummary(HttpServletRequest request, @PathVariable String id) {
        String userId = (String) request.getAttribute(AuthInterceptor.USER_ID_ATTR);
        summaryService.deleteSummary(userId, id);
        return Result.success();
    }
}
