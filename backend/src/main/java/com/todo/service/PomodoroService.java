package com.todo.service;

import com.todo.common.PageResult;
import com.todo.dto.PomodoroInterruptRequest;
import com.todo.dto.PomodoroRequest;
import com.todo.dto.PomodoroStatsVO;
import com.todo.dto.PomodoroVO;
import com.todo.entity.Pomodoro;
import com.todo.entity.Todo;
import com.todo.entity.UserSettings;
import com.todo.exception.BusinessException;
import com.todo.repository.PomodoroRepository;
import com.todo.repository.TodoRepository;
import com.todo.repository.UserSettingsRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 番茄钟服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PomodoroService {

    private final PomodoroRepository pomodoroRepository;
    private final TodoRepository todoRepository;
    private final UserSettingsRepository userSettingsRepository;

    /**
     * 启动番茄钟
     */
    public PomodoroVO startPomodoro(String userId, PomodoroRequest request) {
        // 检查是否已有正在运行的番茄钟
        Optional<Pomodoro> runningPomodoro = pomodoroRepository.findByUserIdAndStatus(userId, "RUNNING");
        if (runningPomodoro.isPresent()) {
            throw new BusinessException("已有正在运行的番茄钟，请先完成或中断当前番茄钟");
        }

        // 如果关联了待办，验证待办是否存在
        if (request.getTodoId() != null && !request.getTodoId().isEmpty()) {
            Todo todo = todoRepository.findById(request.getTodoId())
                    .orElseThrow(() -> new BusinessException("关联的待办不存在"));
            if (!todo.getUserId().equals(userId)) {
                throw new BusinessException("无权访问该待办");
            }
        }

        Pomodoro pomodoro = new Pomodoro();
        pomodoro.setUserId(userId);
        pomodoro.setTodoId(request.getTodoId());
        pomodoro.setName(request.getName());
        pomodoro.setPlannedDuration(request.getPlannedDuration());
        pomodoro.setType(request.getType());
        pomodoro.setStatus("RUNNING");
        pomodoro.setStartTime(LocalDateTime.now());
        pomodoro.setCreatedAt(LocalDateTime.now());
        pomodoro.setUpdatedAt(LocalDateTime.now());

        pomodoro = pomodoroRepository.save(pomodoro);
        log.info("启动番茄钟: userId={}, pomodoroId={}, type={}, duration={}min",
                userId, pomodoro.getId(), pomodoro.getType(), pomodoro.getPlannedDuration());

        return convertToVO(pomodoro);
    }

    /**
     * 完成番茄钟
     */
    public PomodoroVO completePomodoro(String userId, String pomodoroId) {
        Pomodoro pomodoro = pomodoroRepository.findById(pomodoroId)
                .orElseThrow(() -> new BusinessException("番茄钟不存在"));

        if (!pomodoro.getUserId().equals(userId)) {
            throw new BusinessException("无权操作该番茄钟");
        }

        if (!"RUNNING".equals(pomodoro.getStatus())) {
            throw new BusinessException("番茄钟不在运行状态");
        }

        LocalDateTime now = LocalDateTime.now();
        pomodoro.setEndTime(now);
        pomodoro.setStatus("COMPLETED");
        pomodoro.setActualDuration((int) Duration.between(pomodoro.getStartTime(), now).toMinutes());
        pomodoro.setUpdatedAt(now);

        pomodoro = pomodoroRepository.save(pomodoro);
        log.info("完成番茄钟: userId={}, pomodoroId={}, actualDuration={}min",
                userId, pomodoroId, pomodoro.getActualDuration());

        return convertToVO(pomodoro);
    }

    /**
     * 中断番茄钟
     */
    public PomodoroVO interruptPomodoro(String userId, String pomodoroId, PomodoroInterruptRequest request) {
        Pomodoro pomodoro = pomodoroRepository.findById(pomodoroId)
                .orElseThrow(() -> new BusinessException("番茄钟不存在"));

        if (!pomodoro.getUserId().equals(userId)) {
            throw new BusinessException("无权操作该番茄钟");
        }

        if (!"RUNNING".equals(pomodoro.getStatus())) {
            throw new BusinessException("番茄钟不在运行状态");
        }

        LocalDateTime now = LocalDateTime.now();
        pomodoro.setEndTime(now);
        pomodoro.setStatus("INTERRUPTED");
        pomodoro.setActualDuration((int) Duration.between(pomodoro.getStartTime(), now).toMinutes());
        pomodoro.setInterruptReason(request.getReason());
        pomodoro.setUpdatedAt(now);

        pomodoro = pomodoroRepository.save(pomodoro);
        log.info("中断番茄钟: userId={}, pomodoroId={}, actualDuration={}min, reason={}",
                userId, pomodoroId, pomodoro.getActualDuration(), request.getReason());

        return convertToVO(pomodoro);
    }

    /**
     * 获取正在运行的番茄钟
     */
    public PomodoroVO getRunningPomodoro(String userId) {
        return pomodoroRepository.findByUserIdAndStatus(userId, "RUNNING")
                .map(this::convertToVO)
                .orElse(null);
    }

    /**
     * 获取番茄钟历史记录
     */
    public PageResult<PomodoroVO> getPomodoroHistory(String userId, int page, int size,
                                                      LocalDate startDate, LocalDate endDate) {
        Sort sort = Sort.by(Sort.Direction.DESC, "startTime");
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Pomodoro> pomodoroPage;
        if (startDate != null && endDate != null) {
            LocalDateTime start = startDate.atStartOfDay();
            LocalDateTime end = endDate.atTime(LocalTime.MAX);
            List<Pomodoro> list = pomodoroRepository
                    .findByUserIdAndStartTimeBetweenOrderByStartTimeDesc(userId, start, end);

            // 手动分页
            int startIdx = page * size;
            int endIdx = Math.min(startIdx + size, list.size());
            List<Pomodoro> pageContent = startIdx < list.size() ? list.subList(startIdx, endIdx) : List.of();

            List<PomodoroVO> voList = pageContent.stream()
                    .map(this::convertToVO)
                    .collect(Collectors.toList());

            return PageResult.of(voList, list.size(), page, size);
        } else {
            pomodoroPage = pomodoroRepository.findByUserIdOrderByStartTimeDesc(userId, pageable);
            List<PomodoroVO> voList = pomodoroPage.getContent().stream()
                    .map(this::convertToVO)
                    .collect(Collectors.toList());
            return PageResult.of(voList, pomodoroPage.getTotalElements(), page, size);
        }
    }

    /**
     * 获取番茄钟统计
     */
    public PomodoroStatsVO getPomodoroStats(String userId) {
        PomodoroStatsVO stats = new PomodoroStatsVO();

        // 今日统计
        LocalDate today = LocalDate.now();
        LocalDateTime todayStart = today.atStartOfDay();
        LocalDateTime todayEnd = today.atTime(LocalTime.MAX);

        List<Pomodoro> todayPomodoros = pomodoroRepository
                .findByUserIdAndStatusAndStartTimeBetween(userId, "COMPLETED", todayStart, todayEnd);
        stats.setTodayCount(todayPomodoros.size());
        stats.setTodayTotalMinutes(todayPomodoros.stream()
                .mapToInt(Pomodoro::getActualDuration)
                .sum());

        // 本周统计
        LocalDate weekStart = today.minusDays(today.getDayOfWeek().getValue() - 1);
        LocalDateTime weekStartTime = weekStart.atStartOfDay();
        long weekCount = pomodoroRepository.countByUserIdAndStatusAndStartTimeBetween(
                userId, "COMPLETED", weekStartTime, todayEnd);
        stats.setWeekCount((int) weekCount);

        // 本月统计
        LocalDate monthStart = today.withDayOfMonth(1);
        LocalDateTime monthStartTime = monthStart.atStartOfDay();
        long monthCount = pomodoroRepository.countByUserIdAndStatusAndStartTimeBetween(
                userId, "COMPLETED", monthStartTime, todayEnd);
        stats.setMonthCount((int) monthCount);

        // 总计
        long totalCount = pomodoroRepository.countByUserIdAndStatusAndStartTimeBetween(
                userId, "COMPLETED", LocalDateTime.of(2000, 1, 1, 0, 0), todayEnd);
        stats.setTotalCount((int) totalCount);

        // 总专注时长
        List<Pomodoro> allCompleted = pomodoroRepository
                .findByUserIdAndStatusAndStartTimeBetween(
                        userId, "COMPLETED", LocalDateTime.of(2000, 1, 1, 0, 0), todayEnd);
        stats.setTotalMinutes(allCompleted.stream()
                .mapToInt(Pomodoro::getActualDuration)
                .sum());

        return stats;
    }

    /**
     * 获取今日番茄钟统计（用于首页展示）
     */
    public PomodoroStatsVO getTodayStats(String userId) {
        PomodoroStatsVO stats = new PomodoroStatsVO();

        LocalDate today = LocalDate.now();
        LocalDateTime todayStart = today.atStartOfDay();
        LocalDateTime todayEnd = today.atTime(LocalTime.MAX);

        List<Pomodoro> todayPomodoros = pomodoroRepository
                .findByUserIdAndStatusAndStartTimeBetween(userId, "COMPLETED", todayStart, todayEnd);
        stats.setTodayCount(todayPomodoros.size());
        stats.setTodayTotalMinutes(todayPomodoros.stream()
                .mapToInt(Pomodoro::getActualDuration)
                .sum());

        return stats;
    }

    private PomodoroVO convertToVO(Pomodoro pomodoro) {
        PomodoroVO vo = new PomodoroVO();
        vo.setId(pomodoro.getId());
        vo.setTodoId(pomodoro.getTodoId());
        vo.setUserId(pomodoro.getUserId());
        vo.setStartTime(pomodoro.getStartTime());
        vo.setEndTime(pomodoro.getEndTime());
        vo.setPlannedDuration(pomodoro.getPlannedDuration());
        vo.setActualDuration(pomodoro.getActualDuration());
        vo.setStatus(pomodoro.getStatus());
        vo.setType(pomodoro.getType());
        vo.setName(pomodoro.getName());
        vo.setInterruptReason(pomodoro.getInterruptReason());
        vo.setCreatedAt(pomodoro.getCreatedAt());
        vo.setUpdatedAt(pomodoro.getUpdatedAt());

        // 加载关联的待办标题
        if (pomodoro.getTodoId() != null && !pomodoro.getTodoId().isEmpty()) {
            todoRepository.findById(pomodoro.getTodoId())
                    .ifPresent(todo -> vo.setTodoTitle(todo.getTitle()));
        }

        return vo;
    }
}
