package com.todo.service;

import com.todo.dto.UserSettingsRequest;
import com.todo.dto.UserSettingsVO;
import com.todo.entity.UserSettings;
import com.todo.repository.UserSettingsRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

/**
 * 用户设置服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserSettingsService {

    private final UserSettingsRepository userSettingsRepository;

    /**
     * 获取用户设置
     */
    public UserSettingsVO getUserSettings(String userId) {
        UserSettings settings = userSettingsRepository.findByUserId(userId)
                .orElseGet(() -> createDefaultSettings(userId));
        return convertToVO(settings);
    }

    /**
     * 更新用户设置
     */
    public UserSettingsVO updateUserSettings(String userId, UserSettingsRequest request) {
        UserSettings settings = userSettingsRepository.findByUserId(userId)
                .orElseGet(() -> createDefaultSettings(userId));

        settings.setPomodoroWorkDuration(request.getPomodoroWorkDuration());
        settings.setPomodoroBreakDuration(request.getPomodoroBreakDuration());
        if (request.getAutoStartBreak() != null) {
            settings.setAutoStartBreak(request.getAutoStartBreak());
        }
        if (request.getAutoStartNext() != null) {
            settings.setAutoStartNext(request.getAutoStartNext());
        }
        settings.setUpdatedAt(LocalDateTime.now());

        settings = userSettingsRepository.save(settings);
        log.info("更新用户设置: userId={}, workDuration={}min, breakDuration={}min",
                userId, settings.getPomodoroWorkDuration(), settings.getPomodoroBreakDuration());

        return convertToVO(settings);
    }

    /**
     * 获取番茄钟默认时长
     */
    public int getPomodoroWorkDuration(String userId) {
        return userSettingsRepository.findByUserId(userId)
                .map(UserSettings::getPomodoroWorkDuration)
                .orElse(25);
    }

    /**
     * 获取休息默认时长
     */
    public int getPomodoroBreakDuration(String userId) {
        return userSettingsRepository.findByUserId(userId)
                .map(UserSettings::getPomodoroBreakDuration)
                .orElse(5);
    }

    private UserSettings createDefaultSettings(String userId) {
        UserSettings settings = new UserSettings();
        settings.setUserId(userId);
        settings.setPomodoroWorkDuration(25);
        settings.setPomodoroBreakDuration(5);
        settings.setAutoStartBreak(false);
        settings.setAutoStartNext(false);
        settings.setCreatedAt(LocalDateTime.now());
        settings.setUpdatedAt(LocalDateTime.now());
        return userSettingsRepository.save(settings);
    }

    private UserSettingsVO convertToVO(UserSettings settings) {
        UserSettingsVO vo = new UserSettingsVO();
        vo.setId(settings.getId());
        vo.setUserId(settings.getUserId());
        vo.setPomodoroWorkDuration(settings.getPomodoroWorkDuration());
        vo.setPomodoroBreakDuration(settings.getPomodoroBreakDuration());
        vo.setAutoStartBreak(settings.getAutoStartBreak());
        vo.setAutoStartNext(settings.getAutoStartNext());
        vo.setCreatedAt(settings.getCreatedAt());
        vo.setUpdatedAt(settings.getUpdatedAt());
        return vo;
    }
}
