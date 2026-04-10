package com.todo.service;

import com.todo.dto.PomodoroStartRequest;
import com.todo.dto.PomodoroVO;
import com.todo.dto.TodayStatsVO;
import com.todo.entity.Pomodoro;
import com.todo.entity.Todo;
import com.todo.exception.BusinessException;
import com.todo.repository.PomodoroRepository;
import com.todo.repository.TodoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PomodoroServiceTest {

    @Mock
    private PomodoroRepository pomodoroRepository;

    @Mock
    private TodoRepository todoRepository;

    @InjectMocks
    private PomodoroService pomodoroService;

    @Test
    void startPomodoro_WithNonExistentTodo_ShouldThrowException() {
        String userId = "user123";
        PomodoroStartRequest request = new PomodoroStartRequest();
        request.setTodoId("non-existent-todo");
        request.setWorkDuration(25);

        when(pomodoroRepository.hasRunningPomodoro(userId)).thenReturn(false);
        when(todoRepository.findById(request.getTodoId())).thenReturn(Optional.empty());

        assertThrows(BusinessException.class, () -> pomodoroService.startPomodoro(userId, request));
        verify(pomodoroRepository, never()).save(any(Pomodoro.class));
    }

    @Test
    void startPomodoro_WithExistingTodo_ShouldSuccess() {
        String userId = "user123";
        String todoId = "todo123";
        PomodoroStartRequest request = new PomodoroStartRequest();
        request.setTodoId(todoId);
        request.setWorkDuration(25);

        Todo todo = new Todo();
        todo.setId(todoId);
        todo.setUserId(userId);

        when(pomodoroRepository.hasRunningPomodoro(userId)).thenReturn(false);
        when(todoRepository.findById(todoId)).thenReturn(Optional.of(todo));
        when(pomodoroRepository.save(any(Pomodoro.class))).thenAnswer(i -> i.getArgument(0));

        PomodoroVO result = pomodoroService.startPomodoro(userId, request);

        assertNotNull(result);
        assertEquals(todoId, result.getTodoId());
        assertEquals("RUNNING", result.getStatus());
        assertEquals(25, result.getWorkDuration());
        verify(pomodoroRepository, times(1)).save(any(Pomodoro.class));
    }

    @Test
    void startPomodoro_FreePomodoro_ShouldSuccess() {
        String userId = "user123";
        PomodoroStartRequest request = new PomodoroStartRequest();
        request.setWorkDuration(25);

        when(pomodoroRepository.hasRunningPomodoro(userId)).thenReturn(false);
        when(pomodoroRepository.save(any(Pomodoro.class))).thenAnswer(i -> i.getArgument(0));

        PomodoroVO result = pomodoroService.startPomodoro(userId, request);

        assertNotNull(result);
        assertNull(result.getTodoId());
        assertEquals("RUNNING", result.getStatus());
        verify(pomodoroRepository, times(1)).save(any(Pomodoro.class));
    }

    @Test
    void completePomodoro_NormalFlow_ShouldSuccess() {
        String userId = "user123";
        String pomodoroId = "pom123";

        Pomodoro pomodoro = new Pomodoro();
        pomodoro.setId(pomodoroId);
        pomodoro.setUserId(userId);
        pomodoro.setStatus("RUNNING");
        pomodoro.setStartTime(LocalDateTime.now().minusMinutes(25));

        when(pomodoroRepository.findById(pomodoroId)).thenReturn(Optional.of(pomodoro));
        when(pomodoroRepository.save(any(Pomodoro.class))).thenAnswer(i -> i.getArgument(0));

        PomodoroVO result = pomodoroService.completePomodoro(userId, pomodoroId);

        assertNotNull(result);
        assertEquals("COMPLETED", result.getStatus());
        assertNotNull(result.getEndTime());
        assertNotNull(result.getActualDuration());
        verify(pomodoroRepository, times(1)).save(any(Pomodoro.class));
    }

    @Test
    void completePomodoro_NotRunningStatus_ShouldThrowException() {
        String userId = "user123";
        String pomodoroId = "pom123";

        Pomodoro pomodoro = new Pomodoro();
        pomodoro.setId(pomodoroId);
        pomodoro.setUserId(userId);
        pomodoro.setStatus("COMPLETED");

        when(pomodoroRepository.findById(pomodoroId)).thenReturn(Optional.of(pomodoro));

        assertThrows(BusinessException.class, () -> pomodoroService.completePomodoro(userId, pomodoroId));
        verify(pomodoroRepository, never()).save(any(Pomodoro.class));
    }

    @Test
    void interruptPomodoro_NormalFlow_ShouldSuccess() {
        String userId = "user123";
        String pomodoroId = "pom123";

        Pomodoro pomodoro = new Pomodoro();
        pomodoro.setId(pomodoroId);
        pomodoro.setUserId(userId);
        pomodoro.setStatus("RUNNING");
        pomodoro.setStartTime(LocalDateTime.now().minusMinutes(10));

        when(pomodoroRepository.findById(pomodoroId)).thenReturn(Optional.of(pomodoro));
        when(pomodoroRepository.save(any(Pomodoro.class))).thenAnswer(i -> i.getArgument(0));

        PomodoroVO result = pomodoroService.interruptPomodoro(userId, pomodoroId);

        assertNotNull(result);
        assertEquals("INTERRUPTED", result.getStatus());
        assertNotNull(result.getEndTime());
        assertEquals(10, result.getActualDuration(), 1);
        verify(pomodoroRepository, times(1)).save(any(Pomodoro.class));
    }

    @Test
    void getTodayStats_ShouldReturnCorrectStats() {
        String userId = "user123";
        LocalDate today = LocalDate.now();

        Pomodoro p1 = new Pomodoro();
        p1.setActualDuration(25);
        Pomodoro p2 = new Pomodoro();
        p2.setActualDuration(25);

        when(pomodoroRepository.findCompletedPomodorosByUserIdAndDateRange(
                eq(userId), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(List.of(p1, p2));

        TodayStatsVO stats = pomodoroService.getTodayStats(userId);

        assertNotNull(stats);
        assertEquals(2, stats.getPomodoroCount());
        assertEquals(50, stats.getTotalFocusMinutes());
    }

    @Test
    void getTodayStats_WithNoPomodoros_ShouldReturnZeroStats() {
        String userId = "user123";

        when(pomodoroRepository.findCompletedPomodorosByUserIdAndDateRange(
                eq(userId), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(List.of());

        TodayStatsVO stats = pomodoroService.getTodayStats(userId);

        assertNotNull(stats);
        assertEquals(0, stats.getPomodoroCount());
        assertEquals(0, stats.getTotalFocusMinutes());
    }

    @Test
    void startPomodoro_WithAnotherRunningPomodoro_ShouldThrowException() {
        String userId = "user123";
        PomodoroStartRequest request = new PomodoroStartRequest();
        request.setWorkDuration(25);

        when(pomodoroRepository.hasRunningPomodoro(userId)).thenReturn(true);

        assertThrows(BusinessException.class, () -> pomodoroService.startPomodoro(userId, request));
        verify(pomodoroRepository, never()).save(any(Pomodoro.class));
    }
}
