package com.todo.repository;

import com.todo.entity.Tag;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 标签数据访问层
 */
@Repository
public interface TagRepository extends MongoRepository<Tag, String> {
    
    /** 按用户ID查询所有标签 */
    List<Tag> findByUserId(String userId);
    
    /** 检查用户是否存在指定名称的标签 */
    boolean existsByUserIdAndName(String userId, String name);
    
    Optional<Tag> findByName(String name);
    
    boolean existsByName(String name);
}
