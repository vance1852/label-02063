package com.todo.service;

import com.todo.dto.SummaryRequest;
import com.todo.dto.TodayStatsVO;
import com.todo.dto.TodoVO;
import com.todo.dto.TrendVO;
import com.todo.entity.DailySummary;
import com.todo.entity.Todo;
import com.todo.exception.BusinessException;
import com.todo.repository.DailySummaryRepository;
import com.todo.repository.TodoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 每日小计服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DailySummaryService {
    
    private final DailySummaryRepository summaryRepository;
    private final TodoRepository todoRepository;
    private final TodoService todoService;
    
    /**
     * 获取今日统计
     */
    public TodayStatsVO getTodayStats(String userId) {
        LocalDate today = LocalDate.now();
        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime endOfDay = today.atTime(LocalTime.MAX);
        
        List<Todo> todayTodos = todoRepository.findByUserIdAndDeletedAndCreatedAtBetween(
                userId, false, startOfDay, endOfDay);
        
        TodayStatsVO stats = new TodayStatsVO();
        stats.setTotalCount(todayTodos.size());
        stats.setCompletedCount((int) todayTodos.stream()
                .filter(t -> "COMPLETED".equals(t.getStatus())).count());
        stats.setInProgressCount((int) todayTodos.stream()
                .filter(t -> "IN_PROGRESS".equals(t.getStatus())).count());
        stats.setNotStartedCount((int) todayTodos.stream()
                .filter(t -> "NOT_STARTED".equals(t.getStatus())).count());
        
        if (stats.getTotalCount() > 0) {
            stats.setCompletionRate(
                    Math.round(stats.getCompletedCount() * 100.0 / stats.getTotalCount() * 100) / 100.0);
        } else {
            stats.setCompletionRate(0.0);
        }
        
        // 获取耗时Top3(已完成的待办,按完成时间-创建时间排序)
        List<TodoVO> topTodos = todayTodos.stream()
                .filter(t -> "COMPLETED".equals(t.getStatus()) && t.getCompletedAt() != null)
                .sorted((a, b) -> {
                    long durationA = java.time.Duration.between(a.getCreatedAt(), a.getCompletedAt()).toMinutes();
                    long durationB = java.time.Duration.between(b.getCreatedAt(), b.getCompletedAt()).toMinutes();
                    return Long.compare(durationB, durationA);
                })
                .limit(3)
                .map(t -> {
                    TodoVO vo = new TodoVO();
                    vo.setId(t.getId());
                    vo.setTitle(t.getTitle());
                    vo.setStatus(t.getStatus());
                    vo.setCreatedAt(t.getCreatedAt());
                    vo.setCompletedAt(t.getCompletedAt());
                    return vo;
                })
                .collect(Collectors.toList());
        stats.setTopTodos(topTodos);
        
        // 获取今日小结
        summaryRepository.findByUserIdAndSummaryDate(userId, today)
                .ifPresent(s -> stats.setSummary(s.getSummary()));
        
        return stats;
    }
    
    /**
     * 获取趋势数据
     */
    public TrendVO getTrend(String userId, String type) {
        LocalDate endDate = LocalDate.now();
        LocalDate startDate;
        
        if ("month".equals(type)) {
            startDate = endDate.minusDays(30);
        } else {
            startDate = endDate.minusDays(7);
        }
        
        List<DailySummary> summaries = summaryRepository
                .findByUserIdAndSummaryDateBetweenOrderBySummaryDateAsc(userId, startDate, endDate);
        
        TrendVO trend = new TrendVO();
        List<LocalDate> dates = new ArrayList<>();
        List<Integer> totalCounts = new ArrayList<>();
        List<Integer> completedCounts = new ArrayList<>();
        List<Double> completionRates = new ArrayList<>();
        
        // 填充每一天的数据
        LocalDate current = startDate;
        while (!current.isAfter(endDate)) {
            final LocalDate date = current;
            dates.add(date);
            
            DailySummary summary = summaries.stream()
                    .filter(s -> s.getSummaryDate().equals(date))
                    .findFirst()
                    .orElse(null);
            
            if (summary != null) {
                totalCounts.add(summary.getTotalCount());
                completedCounts.add(summary.getCompletedCount());
                completionRates.add(summary.getCompletionRate());
            } else {
                // 实时计算该日数据
                LocalDateTime startOfDay = date.atStartOfDay();
                LocalDateTime endOfDay = date.atTime(LocalTime.MAX);
                
                long total = todoRepository.countByUserIdAndDeletedAndCreatedAtBetween(
                        userId, false, startOfDay, endOfDay);
                long completed = todoRepository.countByUserIdAndDeletedAndStatusAndCreatedAtBetween(
                        userId, false, "COMPLETED", startOfDay, endOfDay);
                
                totalCounts.add((int) total);
                completedCounts.add((int) completed);
                completionRates.add(total > 0 ? Math.round(completed * 100.0 / total * 100) / 100.0 : 0.0);
            }
            
            current = current.plusDays(1);
        }
        
        trend.setDates(dates);
        trend.setTotalCounts(totalCounts);
        trend.setCompletedCounts(completedCounts);
        trend.setCompletionRates(completionRates);
        
        return trend;
    }
    
    /**
     * 获取小计列表（实时计算统计数据）
     */
    public List<DailySummary> getSummaries(String userId, LocalDate startDate, LocalDate endDate) {
        // 限制最多查询31天
        long days = java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate);
        if (days > 31) {
            throw new BusinessException("查询范围不能超过31天");
        }
        
        // 获取用户所有已保存的小结，然后在内存中过滤
        List<DailySummary> allSummaries = summaryRepository.findByUserIdOrderBySummaryDateAsc(userId);
        List<DailySummary> existingSummaries = allSummaries.stream()
                .filter(s -> s.getSummaryDate() != null 
                        && !s.getSummaryDate().isBefore(startDate) 
                        && !s.getSummaryDate().isAfter(endDate))
                .collect(Collectors.toList());
        
        // 调试日志
        log.debug("查询小结: userId={}, startDate={}, endDate={}, 总数={}, 过滤后={}", 
                userId, startDate, endDate, allSummaries.size(), existingSummaries.size());
        for (DailySummary s : existingSummaries) {
            log.debug("已保存小结: date={}, summary={}, id={}", 
                    s.getSummaryDate(), s.getSummary(), s.getId());
        }
        
        List<DailySummary> result = new ArrayList<>();
        
        // 遍历日期范围，实时计算每天的统计数据
        LocalDate current = startDate;
        while (!current.isAfter(endDate)) {
            final LocalDate date = current;
            LocalDateTime startOfDay = date.atStartOfDay();
            LocalDateTime endOfDay = date.atTime(LocalTime.MAX);
            
            // 实时计算统计数据
            long total = todoRepository.countByUserIdAndDeletedAndCreatedAtBetween(
                    userId, false, startOfDay, endOfDay);
            long completed = todoRepository.countByUserIdAndDeletedAndStatusAndCreatedAtBetween(
                    userId, false, "COMPLETED", startOfDay, endOfDay);
            
            // 查找已保存的小结
            DailySummary existing = existingSummaries.stream()
                    .filter(s -> s.getSummaryDate() != null && s.getSummaryDate().equals(date))
                    .findFirst()
                    .orElse(null);
            
            log.debug("日期 {} 匹配结果: existing={}, total={}", date, existing != null ? existing.getId() : "null", total);
            
            // 只返回有小结内容或有待办数据的记录
            if ((existing != null && existing.getSummary() != null && !existing.getSummary().isEmpty()) || total > 0) {
                DailySummary summary;
                if (existing != null) {
                    // 使用已保存的小结，保留所有字段
                    summary = existing;
                    log.debug("使用已保存小结: date={}, summary={}", date, summary.getSummary());
                } else {
                    // 创建新的小结对象
                    summary = new DailySummary();
                    summary.setUserId(userId);
                    summary.setSummaryDate(date);
                }
                // 更新实时计算的统计数据
                summary.setTotalCount((int) total);
                summary.setCompletedCount((int) completed);
                summary.setCompletionRate(total > 0 ? Math.round(completed * 100.0 / total * 100) / 100.0 : 0.0);
                result.add(summary);
            }
            
            current = current.plusDays(1);
        }
        
        return result;
    }
    
    /**
     * 保存每日小结
     */
    public DailySummary saveSummary(String userId, SummaryRequest request) {
        LocalDate date = request.getSummaryDate() != null ? request.getSummaryDate() : LocalDate.now();
        
        DailySummary summary = summaryRepository.findByUserIdAndSummaryDate(userId, date)
                .orElse(new DailySummary());
        
        if (summary.getId() == null) {
            summary.setUserId(userId);
            summary.setSummaryDate(date);
            summary.setCreatedAt(LocalDateTime.now());
        }
        
        summary.setSummary(request.getSummary());
        summary.setUpdatedAt(LocalDateTime.now());
        
        // 更新统计数据
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(LocalTime.MAX);
        
        long total = todoRepository.countByUserIdAndDeletedAndCreatedAtBetween(
                userId, false, startOfDay, endOfDay);
        long completed = todoRepository.countByUserIdAndDeletedAndStatusAndCreatedAtBetween(
                userId, false, "COMPLETED", startOfDay, endOfDay);
        
        summary.setTotalCount((int) total);
        summary.setCompletedCount((int) completed);
        summary.setCompletionRate(total > 0 ? Math.round(completed * 100.0 / total * 100) / 100.0 : 0.0);
        
        summary = summaryRepository.save(summary);
        log.info("保存每日小结: userId={}, date={}", userId, date);
        
        return summary;
    }
    
    /**
     * 更新小结
     */
    public DailySummary updateSummary(String userId, String id, SummaryRequest request) {
        DailySummary summary = summaryRepository.findById(id)
                .orElseThrow(() -> new BusinessException("小结不存在"));
        
        if (!summary.getUserId().equals(userId)) {
            throw new BusinessException("无权修改该小结");
        }
        
        summary.setSummary(request.getSummary());
        summary.setUpdatedAt(LocalDateTime.now());
        
        summary = summaryRepository.save(summary);
        log.info("更新每日小结: userId={}, summaryId={}", userId, id);
        
        return summary;
    }
    
    /**
     * 删除小结
     */
    public void deleteSummary(String userId, String id) {
        DailySummary summary = summaryRepository.findById(id)
                .orElseThrow(() -> new BusinessException("小结不存在"));
        
        if (!summary.getUserId().equals(userId)) {
            throw new BusinessException("无权删除该小结");
        }
        
        summaryRepository.delete(summary);
        log.info("删除每日小结: userId={}, summaryId={}", userId, id);
    }
}
