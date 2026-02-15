package com.todo.repository;

import com.todo.entity.TodoHistory;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;

public interface TodoHistoryRepository extends MongoRepository<TodoHistory, String> {
    List<TodoHistory> findByTodoIdOrderByChangedAtDesc(String todoId);
}
