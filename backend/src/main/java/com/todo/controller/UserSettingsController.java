package com.todo.controller;

import com.todo.common.Result;
import com.todo.dto.UserSettingsRequest;
import com.todo.dto.UserSettingsVO;
import com.todo.interceptor.AuthInterceptor;
import com.todo.service.UserSettingsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 用户设置控制器
 */
@Tag(name = "用户设置")
@RestController
@RequestMapping("/api/settings")
@RequiredArgsConstructor
public class UserSettingsController {

    private final UserSettingsService userSettingsService;

    @Operation(summary = "获取用户设置")
    @GetMapping
    public Result<UserSettingsVO> getUserSettings(HttpServletRequest request) {
        String userId = (String) request.getAttribute(AuthInterceptor.USER_ID_ATTR);
        return Result.success(userSettingsService.getUserSettings(userId));
    }

    @Operation(summary = "更新用户设置")
    @PutMapping
    public Result<UserSettingsVO> updateUserSettings(HttpServletRequest request,
                                                     @Valid @RequestBody UserSettingsRequest settingsRequest) {
        String userId = (String) request.getAttribute(AuthInterceptor.USER_ID_ATTR);
        return Result.success(userSettingsService.updateUserSettings(userId, settingsRequest));
    }
}
