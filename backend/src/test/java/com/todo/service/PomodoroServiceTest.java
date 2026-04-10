package com.todo.service;

import com.todo.common.PageResult;
import com.todo.dto.PomodoroInterruptRequest;
import com.todo.dto.PomodoroRequest;
import com.todo.dto.PomodoroStatsVO;
import com.todo.dto.PomodoroVO;
import com.todo.entity.Pomodoro;
import com.todo.entity.Todo;
import com.todo.exception.BusinessException;
import com.todo.repository.PomodoroRepository;
import com.todo.repository.TodoRepository;
import com.todo.repository.UserSettingsRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PomodoroServiceTest {

    @Mock
    private PomodoroRepository pomodoroRepository;

    @Mock
    private TodoRepository todoRepository;

    @Mock
    private UserSettingsRepository userSettingsRepository;

    @InjectMocks
    private PomodoroService pomodoroService;

    private static final String USER_ID = "user123";
    private static final String TODO_ID = "todo123";
    private static final String POMODORO_ID = "pomodoro123";

    @BeforeEach
    void setUp() {
    }

    @Test
    void startPomodoro_Success_WithTodo() {
        PomodoroRequest request = new PomodoroRequest();
        request.setTodoId(TODO_ID);
        request.setPlannedDuration(25);
        request.setType("WORK");
        request.setName("测试番茄钟");

        Todo todo = new Todo();
        todo.setId(TODO_ID);
        todo.setUserId(USER_ID);
        todo.setTitle("测试待办");

        when(todoRepository.findById(TODO_ID)).thenReturn(Optional.of(todo));
        when(pomodoroRepository.findByUserIdAndStatus(USER_ID, "RUNNING")).thenReturn(Optional.empty());
        when(pomodoroRepository.save(any(Pomodoro.class))).thenAnswer(invocation -> {
            Pomodoro pomodoro = invocation.getArgument(0);
            pomodoro.setId(POMODORO_ID);
            return pomodoro;
        });

        PomodoroVO result = pomodoroService.startPomodoro(USER_ID, request);

        assertNotNull(result);
        assertEquals(POMODORO_ID, result.getId());
        assertEquals(USER_ID, result.getUserId());
        assertEquals(TODO_ID, result.getTodoId());
        assertEquals(25, result.getPlannedDuration());
        assertEquals("WORK", result.getType());
        assertEquals("RUNNING", result.getStatus());
        verify(pomodoroRepository, times(1)).save(any(Pomodoro.class));
    }

    @Test
    void startPomodoro_Success_WithoutTodo() {
        PomodoroRequest request = new PomodoroRequest();
        request.setTodoId(null);
        request.setPlannedDuration(25);
        request.setType("WORK");
        request.setName("自由番茄钟");

        when(pomodoroRepository.findByUserIdAndStatus(USER_ID, "RUNNING")).thenReturn(Optional.empty());
        when(pomodoroRepository.save(any(Pomodoro.class))).thenAnswer(invocation -> {
            Pomodoro pomodoro = invocation.getArgument(0);
            pomodoro.setId(POMODORO_ID);
            return pomodoro;
        });

        PomodoroVO result = pomodoroService.startPomodoro(USER_ID, request);

        assertNotNull(result);
        assertNull(result.getTodoId());
        assertEquals("自由番茄钟", result.getName());
        assertEquals("RUNNING", result.getStatus());
    }

    @Test
    void startPomodoro_Fail_AlreadyRunning() {
        PomodoroRequest request = new PomodoroRequest();
        request.setTodoId(null);
        request.setPlannedDuration(25);
        request.setType("WORK");

        Pomodoro runningPomodoro = new Pomodoro();
        runningPomodoro.setId("existingPomodoro");
        runningPomodoro.setUserId(USER_ID);
        runningPomodoro.setStatus("RUNNING");

        when(pomodoroRepository.findByUserIdAndStatus(USER_ID, "RUNNING"))
                .thenReturn(Optional.of(runningPomodoro));

        BusinessException exception = assertThrows(BusinessException.class, () ->
                pomodoroService.startPomodoro(USER_ID, request));

        assertEquals("已有正在运行的番茄钟，请先完成或中断当前番茄钟", exception.getMessage());
    }

    @Test
    void startPomodoro_Fail_TodoNotFound() {
        PomodoroRequest request = new PomodoroRequest();
        request.setTodoId(TODO_ID);
        request.setPlannedDuration(25);
        request.setType("WORK");

        when(pomodoroRepository.findByUserIdAndStatus(USER_ID, "RUNNING")).thenReturn(Optional.empty());
        when(todoRepository.findById(TODO_ID)).thenReturn(Optional.empty());

        BusinessException exception = assertThrows(BusinessException.class, () ->
                pomodoroService.startPomodoro(USER_ID, request));

        assertEquals("关联的待办不存在", exception.getMessage());
    }

    @Test
    void startPomodoro_Fail_TodoNotOwnedByUser() {
        PomodoroRequest request = new PomodoroRequest();
        request.setTodoId(TODO_ID);
        request.setPlannedDuration(25);
        request.setType("WORK");

        Todo todo = new Todo();
        todo.setId(TODO_ID);
        todo.setUserId("otherUser");
        todo.setTitle("别人的待办");

        when(pomodoroRepository.findByUserIdAndStatus(USER_ID, "RUNNING")).thenReturn(Optional.empty());
        when(todoRepository.findById(TODO_ID)).thenReturn(Optional.of(todo));

        BusinessException exception = assertThrows(BusinessException.class, () ->
                pomodoroService.startPomodoro(USER_ID, request));

        assertEquals("无权访问该待办", exception.getMessage());
    }

    @Test
    void completePomodoro_Success() {
        Pomodoro pomodoro = new Pomodoro();
        pomodoro.setId(POMODORO_ID);
        pomodoro.setUserId(USER_ID);
        pomodoro.setStatus("RUNNING");
        pomodoro.setStartTime(LocalDateTime.now().minusMinutes(25));
        pomodoro.setPlannedDuration(25);

        when(pomodoroRepository.findById(POMODORO_ID)).thenReturn(Optional.of(pomodoro));
        when(pomodoroRepository.save(any(Pomodoro.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PomodoroVO result = pomodoroService.completePomodoro(USER_ID, POMODORO_ID);

        assertNotNull(result);
        assertEquals("COMPLETED", result.getStatus());
        assertNotNull(result.getEndTime());
        assertNotNull(result.getActualDuration());
    }

    @Test
    void completePomodoro_Fail_NotFound() {
        when(pomodoroRepository.findById(POMODORO_ID)).thenReturn(Optional.empty());

        BusinessException exception = assertThrows(BusinessException.class, () ->
                pomodoroService.completePomodoro(USER_ID, POMODORO_ID));

        assertEquals("番茄钟不存在", exception.getMessage());
    }

    @Test
    void completePomodoro_Fail_NotRunning() {
        Pomodoro pomodoro = new Pomodoro();
        pomodoro.setId(POMODORO_ID);
        pomodoro.setUserId(USER_ID);
        pomodoro.setStatus("COMPLETED");

        when(pomodoroRepository.findById(POMODORO_ID)).thenReturn(Optional.of(pomodoro));

        BusinessException exception = assertThrows(BusinessException.class, () ->
                pomodoroService.completePomodoro(USER_ID, POMODORO_ID));

        assertEquals("番茄钟不在运行状态", exception.getMessage());
    }

    @Test
    void interruptPomodoro_Success() {
        Pomodoro pomodoro = new Pomodoro();
        pomodoro.setId(POMODORO_ID);
        pomodoro.setUserId(USER_ID);
        pomodoro.setStatus("RUNNING");
        pomodoro.setStartTime(LocalDateTime.now().minusMinutes(10));
        pomodoro.setPlannedDuration(25);

        PomodoroInterruptRequest request = new PomodoroInterruptRequest();
        request.setReason("有紧急事务");

        when(pomodoroRepository.findById(POMODORO_ID)).thenReturn(Optional.of(pomodoro));
        when(pomodoroRepository.save(any(Pomodoro.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PomodoroVO result = pomodoroService.interruptPomodoro(USER_ID, POMODORO_ID, request);

        assertNotNull(result);
        assertEquals("INTERRUPTED", result.getStatus());
        assertEquals("有紧急事务", result.getInterruptReason());
        assertNotNull(result.getEndTime());
    }

    @Test
    void interruptPomodoro_Fail_NotFound() {
        PomodoroInterruptRequest request = new PomodoroInterruptRequest();
        request.setReason("test");

        when(pomodoroRepository.findById(POMODORO_ID)).thenReturn(Optional.empty());

        BusinessException exception = assertThrows(BusinessException.class, () ->
                pomodoroService.interruptPomodoro(USER_ID, POMODORO_ID, request));

        assertEquals("番茄钟不存在", exception.getMessage());
    }

    @Test
    void interruptPomodoro_Fail_NotRunning() {
        Pomodoro pomodoro = new Pomodoro();
        pomodoro.setId(POMODORO_ID);
        pomodoro.setUserId(USER_ID);
        pomodoro.setStatus("COMPLETED");

        PomodoroInterruptRequest request = new PomodoroInterruptRequest();
        request.setReason("test");

        when(pomodoroRepository.findById(POMODORO_ID)).thenReturn(Optional.of(pomodoro));

        BusinessException exception = assertThrows(BusinessException.class, () ->
                pomodoroService.interruptPomodoro(USER_ID, POMODORO_ID, request));

        assertEquals("番茄钟不在运行状态", exception.getMessage());
    }

    @Test
    void getPomodoroStats_TodayStats() {
        LocalDate today = LocalDate.now();
        LocalDateTime todayStart = today.atStartOfDay();
        LocalDateTime todayEnd = today.atTime(LocalTime.MAX);
        LocalDateTime now = LocalDateTime.now();

        List<Pomodoro> completedPomodoros = List.of(
                createPomodoro("1", USER_ID, "COMPLETED", now.minusHours(3)),
                createPomodoro("2", USER_ID, "COMPLETED", now.minusHours(2)),
                createPomodoro("3", USER_ID, "COMPLETED", now.minusHours(1))
        );

        when(pomodoroRepository.findByUserIdAndStatusAndStartTimeBetween(
                eq(USER_ID), eq("COMPLETED"), any(), any()))
                .thenReturn(completedPomodoros);

        PomodoroStatsVO result = pomodoroService.getTodayStats(USER_ID);

        assertNotNull(result);
        assertEquals(3, result.getTodayCount());
        assertEquals(75, result.getTodayTotalMinutes());
    }

    @Test
    void getPomodoroStats_MultiplePeriods() {
        LocalDate today = LocalDate.now();
        LocalDateTime todayStart = today.atStartOfDay();
        LocalDateTime todayEnd = today.atTime(LocalTime.MAX);

        LocalDateTime now = LocalDateTime.now();
        List<Pomodoro> todayPomodoros = List.of(
                createPomodoro("1", USER_ID, "COMPLETED", now.minusHours(1))
        );

        when(pomodoroRepository.findByUserIdAndStatusAndStartTimeBetween(
                eq(USER_ID), eq("COMPLETED"), any(), any()))
                .thenReturn(todayPomodoros);

        when(pomodoroRepository.countByUserIdAndStatusAndStartTimeBetween(
                eq(USER_ID), eq("COMPLETED"), any(), any()))
                .thenReturn(5L);

        PomodoroStatsVO result = pomodoroService.getPomodoroStats(USER_ID);

        assertNotNull(result);
        assertEquals(1, result.getTodayCount());
        assertEquals(25, result.getTodayTotalMinutes());
        assertEquals(5, result.getWeekCount());
        assertEquals(5, result.getMonthCount());
        assertEquals(5, result.getTotalCount());
        assertEquals(25, result.getTotalMinutes());
    }

    @Test
    void getPomodoroHistory_WithDateRange() {
        LocalDate startDate = LocalDate.now().minusDays(7);
        LocalDate endDate = LocalDate.now();

        List<Pomodoro> pomodoros = List.of(
                createPomodoro("1", USER_ID, "COMPLETED", LocalDateTime.now().minusDays(1)),
                createPomodoro("2", USER_ID, "INTERRUPTED", LocalDateTime.now().minusDays(2))
        );

        when(pomodoroRepository.findByUserIdAndStartTimeBetweenOrderByStartTimeDesc(
                eq(USER_ID), any(), any()))
                .thenReturn(pomodoros);

        PageResult<PomodoroVO> result = pomodoroService.getPomodoroHistory(USER_ID, 0, 10, startDate, endDate);

        assertNotNull(result);
        assertEquals(2, result.getTotal());
        assertEquals(2, result.getRecords().size());
    }

    @Test
    void getRunningPomodoro_Found() {
        Pomodoro runningPomodoro = new Pomodoro();
        runningPomodoro.setId(POMODORO_ID);
        runningPomodoro.setUserId(USER_ID);
        runningPomodoro.setStatus("RUNNING");
        runningPomodoro.setStartTime(LocalDateTime.now());

        when(pomodoroRepository.findByUserIdAndStatus(USER_ID, "RUNNING"))
                .thenReturn(Optional.of(runningPomodoro));

        PomodoroVO result = pomodoroService.getRunningPomodoro(USER_ID);

        assertNotNull(result);
        assertEquals(POMODORO_ID, result.getId());
        assertEquals("RUNNING", result.getStatus());
    }

    @Test
    void getRunningPomodoro_NotFound() {
        when(pomodoroRepository.findByUserIdAndStatus(USER_ID, "RUNNING"))
                .thenReturn(Optional.empty());

        PomodoroVO result = pomodoroService.getRunningPomodoro(USER_ID);

        assertNull(result);
    }

    private Pomodoro createPomodoro(String id, String userId, String status, LocalDateTime startTime) {
        Pomodoro pomodoro = new Pomodoro();
        pomodoro.setId(id);
        pomodoro.setUserId(userId);
        pomodoro.setStatus(status);
        pomodoro.setStartTime(startTime);
        pomodoro.setPlannedDuration(25);
        pomodoro.setActualDuration(25);
        return pomodoro;
    }
}
