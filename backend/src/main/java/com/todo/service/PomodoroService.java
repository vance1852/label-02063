package com.todo.service;

import com.todo.dto.PomodoroStartRequest;
import com.todo.entity.Pomodoro;
import com.todo.entity.Todo;
import com.todo.entity.UserSettings;
import com.todo.exception.BusinessException;
import com.todo.repository.PomodoroRepository;
import com.todo.repository.TodoRepository;
import com.todo.repository.UserSettingsRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class PomodoroService {

    private final PomodoroRepository pomodoroRepository;
    private final TodoRepository todoRepository;
    private final UserSettingsRepository userSettingsRepository;

    private static final int DEFAULT_WORK_DURATION = 25;
    private static final int DEFAULT_BREAK_DURATION = 5;

    public UserSettings getUserSettings(String userId) {
        return userSettingsRepository.findByUserId(userId)
                .orElseGet(() -> {
                    UserSettings settings = new UserSettings();
                    settings.setUserId(userId);
                    settings.setPomodoroWorkDuration(DEFAULT_WORK_DURATION);
                    settings.setPomodoroBreakDuration(DEFAULT_BREAK_DURATION);
                    settings.setCreatedAt(LocalDateTime.now());
                    settings.setUpdatedAt(LocalDateTime.now());
                    return userSettingsRepository.save(settings);
                });
    }

    @Transactional
    public UserSettings updateUserSettings(String userId, Integer workDuration, Integer breakDuration) {
        UserSettings settings = getUserSettings(userId);
        settings.setPomodoroWorkDuration(workDuration);
        settings.setPomodoroBreakDuration(breakDuration);
        settings.setUpdatedAt(LocalDateTime.now());
        return userSettingsRepository.save(settings);
    }

    @Transactional
    public Pomodoro startPomodoro(String userId, PomodoroStartRequest request) {
        String todoId = request.getTodoId();
        if (todoId != null && !todoId.isEmpty()) {
            Todo todo = todoRepository.findById(todoId)
                    .orElseThrow(() -> new BusinessException("关联的待办不存在"));
            if (!todo.getUserId().equals(userId)) {
                throw new BusinessException("无权访问该待办");
            }
        }

        int plannedDuration = request.getDuration() != null ? request.getDuration() :
                getUserSettings(userId).getPomodoroWorkDuration();

        Pomodoro pomodoro = new Pomodoro();
        pomodoro.setUserId(userId);
        pomodoro.setTodoId(todoId);
        pomodoro.setStartTime(LocalDateTime.now());
        pomodoro.setStatus("RUNNING");
        pomodoro.setType(request.getType() != null ? request.getType() : "WORK");
        pomodoro.setPlannedDuration(plannedDuration);
        pomodoro.setCreatedAt(LocalDateTime.now());
        pomodoro.setUpdatedAt(LocalDateTime.now());

        if (todoId != null && !todoId.isEmpty()) {
            Todo todo = todoRepository.findById(todoId).orElseThrow();
            pomodoro.setTodoTitle(todo.getTitle());
        }

        pomodoro = pomodoroRepository.save(pomodoro);
        log.info("启动番茄钟: userId={}, pomodoroId={}, todoId={}, 时长={}分钟", userId, pomodoro.getId(), todoId, plannedDuration);

        return pomodoro;
    }

    @Transactional
    public Pomodoro completePomodoro(String userId, String id) {
        Pomodoro pomodoro = pomodoroRepository.findById(id)
                .orElseThrow(() -> new BusinessException("番茄钟不存在"));

        if (!pomodoro.getUserId().equals(userId)) {
            throw new BusinessException("无权操作该番茄钟");
        }

        if (!"RUNNING".equals(pomodoro.getStatus())) {
            throw new BusinessException("该番茄钟不处于运行状态");
        }

        LocalDateTime endTime = LocalDateTime.now();
        int actualDuration = (int) java.time.Duration.between(pomodoro.getStartTime(), endTime).toMinutes();

        pomodoro.setStatus("COMPLETED");
        pomodoro.setEndTime(endTime);
        pomodoro.setActualDuration(Math.max(actualDuration, 1));
        pomodoro.setUpdatedAt(LocalDateTime.now());

        pomodoro = pomodoroRepository.save(pomodoro);
        log.info("完成番茄钟: userId={}, pomodoroId={}, 实际时长={}分钟", userId, id, actualDuration);

        return pomodoro;
    }

    @Transactional
    public Pomodoro interruptPomodoro(String userId, String id) {
        Pomodoro pomodoro = pomodoroRepository.findById(id)
                .orElseThrow(() -> new BusinessException("番茄钟不存在"));

        if (!pomodoro.getUserId().equals(userId)) {
            throw new BusinessException("无权操作该番茄钟");
        }

        if (!"RUNNING".equals(pomodoro.getStatus())) {
            throw new BusinessException("该番茄钟不处于运行状态");
        }

        LocalDateTime endTime = LocalDateTime.now();
        int actualDuration = (int) java.time.Duration.between(pomodoro.getStartTime(), endTime).toMinutes();

        pomodoro.setStatus("INTERRUPTED");
        pomodoro.setEndTime(endTime);
        pomodoro.setActualDuration(actualDuration);
        pomodoro.setUpdatedAt(LocalDateTime.now());

        pomodoro = pomodoroRepository.save(pomodoro);
        log.info("中断番茄钟: userId={}, pomodoroId={}, 实际时长={}分钟", userId, id, actualDuration);

        return pomodoro;
    }

    public List<Pomodoro> getPomodoroHistory(String userId, LocalDateTime startTime, LocalDateTime endTime) {
        if (startTime != null && endTime != null) {
            return pomodoroRepository.findByUserIdAndStartTimeBetween(userId, startTime, endTime);
        }
        return pomodoroRepository.findByUserIdOrderByStartTimeDesc(userId);
    }

    public Map<String, Object> getTodayStats(String userId) {
        LocalDateTime startOfDay = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        LocalDateTime endOfDay = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);

        List<Pomodoro> completedToday = pomodoroRepository.findByUserIdAndStatusAndStartTimeBetween(
                userId, "COMPLETED", startOfDay, endOfDay);

        int count = completedToday.size();
        int totalMinutes = completedToday.stream()
                .mapToInt(p -> p.getActualDuration() != null ? p.getActualDuration() : 0)
                .sum();

        Map<String, Object> stats = new HashMap<>();
        stats.put("completedCount", count);
        stats.put("totalFocusMinutes", totalMinutes);
        stats.put("hours", totalMinutes / 60);
        stats.put("minutes", totalMinutes % 60);

        return stats;
    }

    public Pomodoro getById(String userId, String id) {
        Pomodoro pomodoro = pomodoroRepository.findById(id)
                .orElseThrow(() -> new BusinessException("番茄钟不存在"));
        if (!pomodoro.getUserId().equals(userId)) {
            throw new BusinessException("无权访问该番茄钟");
        }
        return pomodoro;
    }
}
