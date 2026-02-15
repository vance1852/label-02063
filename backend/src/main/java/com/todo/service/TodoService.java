package com.todo.service;

import com.todo.common.PageResult;
import com.todo.dto.TodoRequest;
import com.todo.dto.TodoVO;
import com.todo.entity.Tag;
import com.todo.entity.Todo;
import com.todo.entity.TodoHistory;
import com.todo.exception.BusinessException;
import com.todo.repository.TagRepository;
import com.todo.repository.TodoHistoryRepository;
import com.todo.repository.TodoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 待办服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TodoService {
    
    private final TodoRepository todoRepository;
    private final TagRepository tagRepository;
    private final TodoHistoryRepository historyRepository;
    
    /**
     * 获取待办列表(分页)
     */
    public PageResult<TodoVO> getTodos(String userId, int page, int size, 
            String status, String priority, String tagId, String sortBy) {
        
        Sort sort = Sort.by(Sort.Direction.DESC, "createdAt");
        if ("priority".equals(sortBy)) {
            sort = Sort.by(Sort.Direction.ASC, "priority");
        } else if ("dueDate".equals(sortBy)) {
            sort = Sort.by(Sort.Direction.ASC, "dueDate");
        }
        
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Todo> todoPage;
        
        if (status != null && !status.isEmpty()) {
            if ("INCOMPLETE".equals(status)) {
                // 未完成 = 未开始 + 进行中
                todoPage = todoRepository.findByUserIdAndDeletedAndStatusIn(userId, false, 
                        List.of("NOT_STARTED", "IN_PROGRESS"), pageable);
            } else {
                todoPage = todoRepository.findByUserIdAndDeletedAndStatus(userId, false, status, pageable);
            }
        } else if (priority != null && !priority.isEmpty()) {
            todoPage = todoRepository.findByUserIdAndDeletedAndPriority(userId, false, priority, pageable);
        } else if (tagId != null && !tagId.isEmpty()) {
            todoPage = todoRepository.findByUserIdAndDeletedAndTagIdsContaining(userId, false, tagId, pageable);
        } else {
            todoPage = todoRepository.findByUserIdAndDeleted(userId, false, pageable);
        }
        
        List<TodoVO> voList = todoPage.getContent().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        return PageResult.of(voList, todoPage.getTotalElements(), page, size);
    }
    
    /**
     * 获取待办详情
     */
    public TodoVO getTodoById(String userId, String id) {
        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new BusinessException("待办不存在"));
        
        if (!todo.getUserId().equals(userId)) {
            throw new BusinessException("无权访问该待办");
        }
        
        return convertToVO(todo);
    }
    
    /**
     * 新增待办
     */
    public TodoVO createTodo(String userId, TodoRequest request) {
        Todo todo = new Todo();
        todo.setTitle(request.getTitle());
        todo.setDescription(request.getDescription());
        todo.setPriority(request.getPriority());
        todo.setDueDate(request.getDueDate());
        todo.setTagIds(request.getTagIds());
        todo.setRepeatType(request.getRepeatType());
        todo.setUserId(userId);
        todo.setStatus("NOT_STARTED");
        todo.setDeleted(false);
        todo.setCreatedAt(LocalDateTime.now());
        todo.setUpdatedAt(LocalDateTime.now());
        
        todo = todoRepository.save(todo);
        log.info("新增待办: userId={}, todoId={}, title={}", userId, todo.getId(), todo.getTitle());
        
        return convertToVO(todo);
    }
    
    /**
     * 更新待办
     */
    public TodoVO updateTodo(String userId, String id, TodoRequest request) {
        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new BusinessException("待办不存在"));
        
        if (!todo.getUserId().equals(userId)) {
            throw new BusinessException("无权修改该待办");
        }
        
        todo.setTitle(request.getTitle());
        todo.setDescription(request.getDescription());
        todo.setPriority(request.getPriority());
        todo.setDueDate(request.getDueDate());
        todo.setTagIds(request.getTagIds());
        todo.setRepeatType(request.getRepeatType());
        todo.setUpdatedAt(LocalDateTime.now());
        
        todo = todoRepository.save(todo);
        log.info("更新待办: userId={}, todoId={}", userId, id);
        
        return convertToVO(todo);
    }
    
    /**
     * 更新待办状态
     */
    public TodoVO updateStatus(String userId, String id, String status) {
        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new BusinessException("待办不存在"));
        
        if (!todo.getUserId().equals(userId)) {
            throw new BusinessException("无权修改该待办");
        }
        
        String oldStatus = todo.getStatus();
        todo.setStatus(status);
        todo.setUpdatedAt(LocalDateTime.now());
        
        if ("COMPLETED".equals(status)) {
            todo.setCompletedAt(LocalDateTime.now());
        } else {
            todo.setCompletedAt(null);
        }
        
        todo = todoRepository.save(todo);
        
        // 记录状态变更历史
        saveHistory(id, userId, "status", oldStatus, status);
        
        log.info("更新待办状态: userId={}, todoId={}, {} -> {}", userId, id, oldStatus, status);
        
        return convertToVO(todo);
    }
    
    /**
     * 软删除待办
     */
    public void deleteTodo(String userId, String id) {
        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new BusinessException("待办不存在"));
        
        if (!todo.getUserId().equals(userId)) {
            throw new BusinessException("无权删除该待办");
        }
        
        todo.setDeleted(true);
        todo.setDeletedAt(LocalDateTime.now());
        todo.setUpdatedAt(LocalDateTime.now());
        todoRepository.save(todo);
        
        log.info("软删除待办: userId={}, todoId={}", userId, id);
    }
    
    /**
     * 获取回收站列表
     */
    public PageResult<TodoVO> getTrash(String userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "deletedAt"));
        Page<Todo> todoPage = todoRepository.findByUserIdAndDeleted(userId, true, pageable);
        
        List<TodoVO> voList = todoPage.getContent().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        return PageResult.of(voList, todoPage.getTotalElements(), page, size);
    }
    
    /**
     * 恢复待办
     */
    public TodoVO restoreTodo(String userId, String id) {
        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new BusinessException("待办不存在"));
        
        if (!todo.getUserId().equals(userId)) {
            throw new BusinessException("无权操作该待办");
        }
        
        todo.setDeleted(false);
        todo.setDeletedAt(null);
        todo.setUpdatedAt(LocalDateTime.now());
        todo = todoRepository.save(todo);
        
        log.info("恢复待办: userId={}, todoId={}", userId, id);
        
        return convertToVO(todo);
    }
    
    /**
     * 彻底删除待办
     */
    public void permanentDelete(String userId, String id) {
        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new BusinessException("待办不存在"));
        
        if (!todo.getUserId().equals(userId)) {
            throw new BusinessException("无权删除该待办");
        }
        
        todoRepository.delete(todo);
        log.info("彻底删除待办: userId={}, todoId={}", userId, id);
    }
    
    /**
     * 清空回收站
     */
    public void clearTrash(String userId) {
        Pageable pageable = PageRequest.of(0, 1000);
        Page<Todo> trashPage = todoRepository.findByUserIdAndDeleted(userId, true, pageable);
        todoRepository.deleteAll(trashPage.getContent());
        log.info("清空回收站: userId={}, count={}", userId, trashPage.getTotalElements());
    }
    
    /**
     * 批量恢复回收站
     */
    public void restoreAllTrash(String userId) {
        Pageable pageable = PageRequest.of(0, 1000);
        Page<Todo> trashPage = todoRepository.findByUserIdAndDeleted(userId, true, pageable);
        List<Todo> todos = trashPage.getContent();
        LocalDateTime now = LocalDateTime.now();
        for (Todo todo : todos) {
            todo.setDeleted(false);
            todo.setDeletedAt(null);
            todo.setUpdatedAt(now);
        }
        todoRepository.saveAll(todos);
        log.info("批量恢复回收站: userId={}, count={}", userId, todos.size());
    }
    
    /**
     * 获取状态历史
     */
    public List<TodoHistory> getHistory(String userId, String todoId) {
        Todo todo = todoRepository.findById(todoId)
                .orElseThrow(() -> new BusinessException("待办不存在"));
        
        if (!todo.getUserId().equals(userId)) {
            throw new BusinessException("无权查看该待办");
        }
        
        return historyRepository.findByTodoIdOrderByChangedAtDesc(todoId);
    }
    
    /**
     * 获取即将到期的待办
     */
    public List<TodoVO> getDueSoonTodos(String userId) {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        List<Todo> todos = todoRepository.findByUserIdAndDueDateBefore(userId, tomorrow);
        
        return todos.stream()
                .filter(t -> !t.getDeleted() && !"COMPLETED".equals(t.getStatus()) && !"CANCELLED".equals(t.getStatus()))
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }
    
    /**
     * 获取活跃待办(用于统计)
     */
    public List<Todo> getActiveTodos(String userId) {
        return todoRepository.findActiveByUserId(userId);
    }
    
    /**
     * 获取指定日期范围的待办
     */
    public List<Todo> getTodosByDateRange(String userId, LocalDateTime start, LocalDateTime end) {
        return todoRepository.findByUserIdAndDeletedAndCreatedAtBetween(userId, false, start, end);
    }
    
    private void saveHistory(String todoId, String userId, String field, String oldValue, String newValue) {
        TodoHistory history = new TodoHistory();
        history.setTodoId(todoId);
        history.setUserId(userId);
        history.setField(field);
        history.setOldValue(oldValue);
        history.setNewValue(newValue);
        history.setChangedAt(LocalDateTime.now());
        historyRepository.save(history);
    }
    
    private TodoVO convertToVO(Todo todo) {
        TodoVO vo = new TodoVO();
        vo.setId(todo.getId());
        vo.setTitle(todo.getTitle());
        vo.setDescription(todo.getDescription());
        vo.setStatus(todo.getStatus());
        vo.setPriority(todo.getPriority());
        vo.setDueDate(todo.getDueDate());
        vo.setRepeatType(todo.getRepeatType());
        vo.setDeleted(todo.getDeleted());
        vo.setCreatedAt(todo.getCreatedAt());
        vo.setCompletedAt(todo.getCompletedAt());
        vo.setUpdatedAt(todo.getUpdatedAt());
        
        // 加载标签
        if (todo.getTagIds() != null && !todo.getTagIds().isEmpty()) {
            List<Tag> tags = tagRepository.findAllById(todo.getTagIds());
            vo.setTags(tags);
        } else {
            vo.setTags(new ArrayList<>());
        }
        
        // 计算是否过期/即将到期
        if (todo.getDueDate() != null) {
            LocalDate today = LocalDate.now();
            vo.setOverdue(todo.getDueDate().isBefore(today) && 
                    !"COMPLETED".equals(todo.getStatus()) && !"CANCELLED".equals(todo.getStatus()));
            vo.setDueSoon(todo.getDueDate().equals(today) || 
                    (todo.getDueDate().isAfter(today) && todo.getDueDate().isBefore(today.plusDays(2))));
        } else {
            vo.setOverdue(false);
            vo.setDueSoon(false);
        }
        
        return vo;
    }
}
