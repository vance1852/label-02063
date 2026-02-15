package com.todo.service;

import com.todo.dto.LoginRequest;
import com.todo.dto.LoginResponse;
import com.todo.dto.PasswordRequest;
import com.todo.entity.User;
import com.todo.exception.BusinessException;
import com.todo.repository.UserRepository;
import com.todo.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

/**
 * 认证服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {
    
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    
    /**
     * 用户登录
     */
    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new BusinessException("用户名或密码错误"));
        
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }
        
        // 根据 rememberMe 生成不同有效期的 token
        boolean rememberMe = request.getRememberMe() != null && request.getRememberMe();
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), rememberMe);
        log.info("用户登录成功: {}, 记住登录: {}", user.getUsername(), rememberMe);
        
        return new LoginResponse(token, user.getUsername(), user.getId());
    }
    
    /**
     * 获取当前用户
     */
    public User getCurrentUser(String userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));
    }
    
    /**
     * 修改密码
     */
    public void changePassword(String userId, PasswordRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        
        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new BusinessException("旧密码错误");
        }
        
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);
        
        log.info("用户修改密码成功: {}", user.getUsername());
    }
    
    /**
     * 初始化默认用户
     * @return 返回用户对象，如果用户已存在则返回已存在的用户
     */
    public User initDefaultUser() {
        return userRepository.findByUsername("admin")
                .orElseGet(() -> {
                    User user = new User();
                    user.setUsername("admin");
                    user.setPassword(passwordEncoder.encode("admin123"));
                    user.setCreatedAt(LocalDateTime.now());
                    user.setUpdatedAt(LocalDateTime.now());
                    user = userRepository.save(user);
                    log.info("默认用户创建成功: admin/admin123");
                    return user;
                });
    }
}
