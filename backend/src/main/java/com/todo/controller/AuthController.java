package com.todo.controller;

import com.todo.common.Result;
import com.todo.dto.LoginRequest;
import com.todo.dto.LoginResponse;
import com.todo.dto.PasswordRequest;
import com.todo.entity.User;
import com.todo.interceptor.AuthInterceptor;
import com.todo.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 认证控制器
 */
@Tag(name = "认证管理")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    
    private final AuthService authService;
    
    @Operation(summary = "用户登录")
    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return Result.success(authService.login(request));
    }
    
    @Operation(summary = "获取当前用户")
    @GetMapping("/current")
    public Result<User> getCurrentUser(HttpServletRequest request) {
        String userId = (String) request.getAttribute(AuthInterceptor.USER_ID_ATTR);
        User user = authService.getCurrentUser(userId);
        user.setPassword(null); // 不返回密码
        return Result.success(user);
    }
    
    @Operation(summary = "修改密码")
    @PutMapping("/password")
    public Result<Void> changePassword(HttpServletRequest request, 
            @Valid @RequestBody PasswordRequest passwordRequest) {
        String userId = (String) request.getAttribute(AuthInterceptor.USER_ID_ATTR);
        authService.changePassword(userId, passwordRequest);
        return Result.success();
    }
    
    @Operation(summary = "登出")
    @PostMapping("/logout")
    public Result<Void> logout() {
        return Result.success();
    }
}
