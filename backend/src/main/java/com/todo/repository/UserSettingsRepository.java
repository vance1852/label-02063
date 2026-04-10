package com.todo.repository;

import com.todo.entity.UserSettings;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

/**
 * 用户设置仓库
 */
@Repository
public interface UserSettingsRepository extends MongoRepository<UserSettings, String> {

    /**
     * 根据用户ID查找设置
     */
    Optional<UserSettings> findByUserId(String userId);
}
