package com.todo.service;

import com.todo.dto.PomodoroStartRequest;
import com.todo.entity.Pomodoro;
import com.todo.entity.Todo;
import com.todo.entity.UserSettings;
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

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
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

    @Mock
    private UserSettingsRepository userSettingsRepository;

    @InjectMocks
    private PomodoroService pomodoroService;

    private String testUserId;
    private String testTodoId;
    private String testPomodoroId;

    @BeforeEach
    void setUp() {
        testUserId = "test-user-123";
        testTodoId = "test-todo-456";
        testPomodoroId = "test-pomodoro-789";
    }

    @Test
    void getUserSettings_ShouldReturnExistingSettings() {
        UserSettings existingSettings = new UserSettings();
        existingSettings.setUserId(testUserId);
        existingSettings.setPomodoroWorkDuration(25);
        existingSettings.setPomodoroBreakDuration(5);

        when(userSettingsRepository.findByUserId(testUserId)).thenReturn(Optional.of(existingSettings));

        UserSettings result = pomodoroService.getUserSettings(testUserId);

        assertNotNull(result);
        assertEquals(25, result.getPomodoroWorkDuration());
        assertEquals(5, result.getPomodoroBreakDuration());
        verify(userSettingsRepository, never()).save(any());
    }

    @Test
    void getUserSettings_ShouldCreateDefaultWhenNotExists() {
        when(userSettingsRepository.findByUserId(testUserId)).thenReturn(Optional.empty());
        when(userSettingsRepository.save(any(UserSettings.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserSettings result = pomodoroService.getUserSettings(testUserId);

        assertNotNull(result);
        assertEquals(25, result.getPomodoroWorkDuration());
        assertEquals(5, result.getPomodoroBreakDuration());
        verify(userSettingsRepository, times(1)).save(any());
    }

    @Test
    void startPomodoro_ShouldStartSuccessfullyWithoutTodo() {
        PomodoroStartRequest request = new PomodoroStartRequest();
        request.setType("WORK");
        request.setDuration(25);

        UserSettings settings = new UserSettings();
        settings.setUserId(testUserId);
        settings.setPomodoroWorkDuration(25);

        when(userSettingsRepository.findByUserId(testUserId)).thenReturn(Optional.of(settings));
        when(pomodoroRepository.save(any(Pomodoro.class))).thenAnswer(invocation -> {
            Pomodoro p = invocation.getArgument(0);
            p.setId(testPomodoroId);
            return p;
        });

        Pomodoro result = pomodoroService.startPomodoro(testUserId, request);

        assertNotNull(result);
        assertEquals(testPomodoroId, result.getId());
        assertEquals("RUNNING", result.getStatus());
        assertEquals(25, result.getPlannedDuration());
        verify(pomodoroRepository, times(1)).save(any(Pomodoro.class));
    }

    @Test
    void startPomodoro_WithNonExistingTodo_ShouldThrowException() {
        PomodoroStartRequest request = new PomodoroStartRequest();
        request.setTodoId("non-existing-todo");

        when(todoRepository.findById("non-existing-todo")).thenReturn(Optional.empty());

        assertThrows(BusinessException.class, () -> pomodoroService.startPomodoro(testUserId, request));
    }

    @Test
    void completePomodoro_ShouldCompleteSuccessfully() {
        Pomodoro runningPomodoro = new Pomodoro();
        runningPomodoro.setId(testPomodoroId);
        runningPomodoro.setUserId(testUserId);
        runningPomodoro.setStatus("RUNNING");
        runningPomodoro.setStartTime(LocalDateTime.now().minusMinutes(25));

        when(pomodoroRepository.findById(testPomodoroId)).thenReturn(Optional.of(runningPomodoro));
        when(pomodoroRepository.save(any(Pomodoro.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Pomodoro result = pomodoroService.completePomodoro(testUserId, testPomodoroId);

        assertEquals("COMPLETED", result.getStatus());
        assertNotNull(result.getEndTime());
        assertNotNull(result.getActualDuration());
        assertTrue(result.getActualDuration() >= 25);
    }

    @Test
    void completePomodoro_NotRunning_ShouldThrowException() {
        Pomodoro completedPomodoro = new Pomodoro();
        completedPomodoro.setId(testPomodoroId);
        completedPomodoro.setUserId(testUserId);
        completedPomodoro.setStatus("COMPLETED");

        when(pomodoroRepository.findById(testPomodoroId)).thenReturn(Optional.of(completedPomodoro));

        assertThrows(BusinessException.class, () -> pomodoroService.completePomodoro(testUserId, testPomodoroId));
    }

    @Test
    void interruptPomodoro_ShouldInterruptSuccessfully() {
        Pomodoro runningPomodoro = new Pomodoro();
        runningPomodoro.setId(testPomodoroId);
        runningPomodoro.setUserId(testUserId);
        runningPomodoro.setStatus("RUNNING");
        runningPomodoro.setStartTime(LocalDateTime.now().minusMinutes(10));

        when(pomodoroRepository.findById(testPomodoroId)).thenReturn(Optional.of(runningPomodoro));
        when(pomodoroRepository.save(any(Pomodoro.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Pomodoro result = pomodoroService.interruptPomodoro(testUserId, testPomodoroId);

        assertEquals("INTERRUPTED", result.getStatus());
        assertNotNull(result.getEndTime());
        assertNotNull(result.getActualDuration());
        assertTrue(result.getActualDuration() >= 10);
    }

    @Test
    void getTodayStats_ShouldReturnCorrectStats() {
        Pomodoro completed1 = new Pomodoro();
        completed1.setStatus("COMPLETED");
        completed1.setActualDuration(25);

        Pomodoro completed2 = new Pomodoro();
        completed2.setStatus("COMPLETED");
        completed2.setActualDuration(30);

        List<Pomodoro> completedList = List.of(completed1, completed2);

        when(pomodoroRepository.findByUserIdAndStatusAndStartTimeBetween(
                eq(testUserId), eq("COMPLETED"), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(completedList);

        Map<String, Object> stats = pomodoroService.getTodayStats(testUserId);

        assertEquals(2, stats.get("completedCount"));
        assertEquals(55, stats.get("totalFocusMinutes"));
        assertEquals(0, stats.get("hours"));
        assertEquals(55, stats.get("minutes"));
    }

    @Test
    void startAndCompletePomodoro_FullFlow_ShouldWork() {
        PomodoroStartRequest startRequest = new PomodoroStartRequest();

        Todo testTodo = new Todo();
        testTodo.setId(testTodoId);
        testTodo.setUserId(testUserId);
        testTodo.setTitle("Test Todo");

        when(todoRepository.findById(testTodoId)).thenReturn(Optional.of(testTodo));

        UserSettings settings = new UserSettings();
        settings.setUserId(testUserId);
        settings.setPomodoroWorkDuration(25);
        when(userSettingsRepository.findByUserId(testUserId)).thenReturn(Optional.of(settings));

        Pomodoro runningPomodoro = new Pomodoro();
        runningPomodoro.setId(testPomodoroId);
        runningPomodoro.setUserId(testUserId);
        runningPomodoro.setTodoId(testTodoId);
        runningPomodoro.setTodoTitle("Test Todo");
        runningPomodoro.setStatus("RUNNING");
        runningPomodoro.setStartTime(LocalDateTime.now().minusMinutes(25));
        runningPomodoro.setPlannedDuration(25);

        when(pomodoroRepository.save(any(Pomodoro.class))).thenReturn(runningPomodoro);

        Pomodoro started = pomodoroService.startPomodoro(testUserId, startRequest);
        assertEquals("RUNNING", started.getStatus());

        when(pomodoroRepository.findById(testPomodoroId)).thenReturn(Optional.of(runningPomodoro));
        when(pomodoroRepository.save(any(Pomodoro.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Pomodoro completed = pomodoroService.completePomodoro(testUserId, testPomodoroId);
        assertEquals("COMPLETED", completed.getStatus());

        verify(pomodoroRepository, times(2)).save(any(Pomodoro.class));
    }
}
