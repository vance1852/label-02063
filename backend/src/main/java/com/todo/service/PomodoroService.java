package com.todo.service;

import com.todo.common.PageResult;
import com.todo.dto.PomodoroStartRequest;
import com.todo.dto.PomodoroVO;
import com.todo.dto.TodayStatsVO;
import com.todo.entity.Pomodoro;
import com.todo.entity.Todo;
import com.todo.exception.BusinessException;
import com.todo.repository.PomodoroRepository;
import com.todo.repository.TodoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PomodoroService {

    private final PomodoroRepository pomodoroRepository;
    private final TodoRepository todoRepository;

    public PomodoroVO startPomodoro(String userId, PomodoroStartRequest request) {
        if (pomodoroRepository.hasRunningPomodoro(userId)) {
            throw new BusinessException("当前已有正在运行的番茄钟，请先完成或中断它");
        }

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
        pomodoro.setWorkDuration(request.getWorkDuration());
        pomodoro.setStatus("RUNNING");
        pomodoro.setType(request.getType());
        pomodoro.setStartTime(LocalDateTime.now());
        pomodoro.setCreatedAt(LocalDateTime.now());
        pomodoro.setUpdatedAt(LocalDateTime.now());

        pomodoro = pomodoroRepository.save(pomodoro);
        log.info("启动番茄钟: userId={}, pomodoroId={}", userId, pomodoro.getId());

        return convertToVO(pomodoro);
    }

    public PomodoroVO completePomodoro(String userId, String id) {
        Pomodoro pomodoro = pomodoroRepository.findById(id)
                .orElseThrow(() -> new BusinessException("番茄钟不存在"));

        if (!pomodoro.getUserId().equals(userId)) {
            throw new BusinessException("无权操作该番茄钟");
        }

        if (!"RUNNING".equals(pomodoro.getStatus())) {
            throw new BusinessException("该番茄钟不是运行状态");
        }

        LocalDateTime now = LocalDateTime.now();
        pomodoro.setStatus("COMPLETED");
        pomodoro.setEndTime(now);
        pomodoro.setActualDuration((int) java.time.Duration.between(pomodoro.getStartTime(), now).toMinutes());
        pomodoro.setUpdatedAt(now);

        pomodoro = pomodoroRepository.save(pomodoro);
        log.info("完成番茄钟: userId={}, pomodoroId={}", userId, id);

        return convertToVO(pomodoro);
    }

    public PomodoroVO interruptPomodoro(String userId, String id) {
        Pomodoro pomodoro = pomodoroRepository.findById(id)
                .orElseThrow(() -> new BusinessException("番茄钟不存在"));

        if (!pomodoro.getUserId().equals(userId)) {
            throw new BusinessException("无权操作该番茄钟");
        }

        if (!"RUNNING".equals(pomodoro.getStatus())) {
            throw new BusinessException("该番茄钟不是运行状态");
        }

        LocalDateTime now = LocalDateTime.now();
        pomodoro.setStatus("INTERRUPTED");
        pomodoro.setEndTime(now);
        pomodoro.setActualDuration((int) java.time.Duration.between(pomodoro.getStartTime(), now).toMinutes());
        pomodoro.setUpdatedAt(now);

        pomodoro = pomodoroRepository.save(pomodoro);
        log.info("中断番茄钟: userId={}, pomodoroId={}", userId, id);

        return convertToVO(pomodoro);
    }

    public PageResult<PomodoroVO> getPomodoroHistory(String userId, int page, int size, LocalDate startDate, LocalDate endDate) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Pomodoro> pomodoroPage;

        if (startDate != null && endDate != null) {
            LocalDateTime start = startDate.atStartOfDay();
            LocalDateTime end = endDate.atTime(LocalTime.MAX);
            pomodoroPage = pomodoroRepository.findByUserIdAndStartTimeBetween(userId, start, end, pageable);
        } else {
            pomodoroPage = pomodoroRepository.findByUserIdOrderByStartTimeDesc(userId, pageable);
        }

        List<String> todoIds = pomodoroPage.getContent().stream()
                .map(Pomodoro::getTodoId)
                .filter(todoId -> todoId != null && !todoId.isEmpty())
                .distinct()
                .collect(Collectors.toList());

        Map<String, String> todoTitleMap = todoRepository.findAllById(todoIds).stream()
                .collect(Collectors.toMap(Todo::getId, Todo::getTitle));

        List<PomodoroVO> voList = pomodoroPage.getContent().stream()
                .map(pomodoro -> {
                    PomodoroVO vo = convertToVO(pomodoro);
                    if (pomodoro.getTodoId() != null) {
                        vo.setTodoTitle(todoTitleMap.get(pomodoro.getTodoId()));
                    }
                    return vo;
                })
                .collect(Collectors.toList());

        return PageResult.of(voList, pomodoroPage.getTotalElements(), page, size);
    }

    public TodayStatsVO getTodayStats(String userId) {
        LocalDate today = LocalDate.now();
        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime endOfDay = today.atTime(LocalTime.MAX);

        List<Pomodoro> completedPomodoros = pomodoroRepository.findCompletedPomodorosByUserIdAndDateRange(
                userId, startOfDay, endOfDay);

        TodayStatsVO stats = new TodayStatsVO();
        stats.setPomodoroCount(completedPomodoros.size());
        stats.setTotalFocusMinutes(completedPomodoros.stream()
                .mapToInt(p -> p.getActualDuration() != null ? p.getActualDuration() : 0)
                .sum());

        return stats;
    }

    private PomodoroVO convertToVO(Pomodoro pomodoro) {
        PomodoroVO vo = new PomodoroVO();
        vo.setId(pomodoro.getId());
        vo.setTodoId(pomodoro.getTodoId());
        vo.setStartTime(pomodoro.getStartTime());
        vo.setEndTime(pomodoro.getEndTime());
        vo.setWorkDuration(pomodoro.getWorkDuration());
        vo.setActualDuration(pomodoro.getActualDuration());
        vo.setStatus(pomodoro.getStatus());
        vo.setType(pomodoro.getType());
        vo.setCreatedAt(pomodoro.getCreatedAt());
        return vo;
    }
}
