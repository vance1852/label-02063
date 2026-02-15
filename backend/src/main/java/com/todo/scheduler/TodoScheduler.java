package com.todo.scheduler;

import com.todo.entity.Todo;
import com.todo.repository.TodoRepository;
import com.todo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 定时任务调度器
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TodoScheduler {
    
    private final TodoRepository todoRepository;
    private final UserRepository userRepository;
    
    /**
     * 每天凌晨2点清理过期的回收站数据(7天)
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void cleanExpiredTrash() {
        log.info("开始清理过期回收站数据...");
        LocalDateTime expireTime = LocalDateTime.now().minusDays(7);
        
        userRepository.findAll().forEach(user -> {
            List<Todo> expiredTodos = todoRepository.findExpiredTrash(user.getId(), expireTime);
            if (!expiredTodos.isEmpty()) {
                todoRepository.deleteAll(expiredTodos);
                log.info("清理用户 {} 的过期待办 {} 条", user.getUsername(), expiredTodos.size());
            }
        });
        
        log.info("过期回收站数据清理完成");
    }
    
    /**
     * 每天凌晨1点生成重复待办
     */
    @Scheduled(cron = "0 0 1 * * ?")
    public void generateRepeatTodos() {
        log.info("开始生成重复待办...");
        LocalDate today = LocalDate.now();
        
        userRepository.findAll().forEach(user -> {
            List<Todo> repeatTodos = todoRepository.findCompletedRepeatTodos(user.getId());
            
            for (Todo todo : repeatTodos) {
                boolean shouldGenerate = false;
                
                switch (todo.getRepeatType()) {
                    case "DAILY":
                        shouldGenerate = true;
                        break;
                    case "WEEKLY":
                        shouldGenerate = todo.getCompletedAt() != null && 
                                todo.getCompletedAt().toLocalDate().plusWeeks(1).equals(today);
                        break;
                    case "MONTHLY":
                        shouldGenerate = todo.getCompletedAt() != null && 
                                todo.getCompletedAt().toLocalDate().plusMonths(1).equals(today);
                        break;
                }
                
                if (shouldGenerate) {
                    Todo newTodo = new Todo();
                    newTodo.setTitle(todo.getTitle());
                    newTodo.setDescription(todo.getDescription());
                    newTodo.setPriority(todo.getPriority());
                    newTodo.setTagIds(todo.getTagIds());
                    newTodo.setRepeatType(todo.getRepeatType());
                    newTodo.setUserId(todo.getUserId());
                    newTodo.setStatus("NOT_STARTED");
                    newTodo.setDeleted(false);
                    newTodo.setCreatedAt(LocalDateTime.now());
                    newTodo.setUpdatedAt(LocalDateTime.now());
                    
                    // 设置新的截止日期
                    if (todo.getDueDate() != null) {
                        switch (todo.getRepeatType()) {
                            case "DAILY":
                                newTodo.setDueDate(today);
                                break;
                            case "WEEKLY":
                                newTodo.setDueDate(today.plusWeeks(1));
                                break;
                            case "MONTHLY":
                                newTodo.setDueDate(today.plusMonths(1));
                                break;
                        }
                    }
                    
                    todoRepository.save(newTodo);
                    log.info("生成重复待办: userId={}, title={}", user.getId(), newTodo.getTitle());
                }
            }
        });
        
        log.info("重复待办生成完成");
    }
}
