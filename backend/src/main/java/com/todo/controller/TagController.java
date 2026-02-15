package com.todo.controller;

import com.todo.common.Result;
import com.todo.dto.TagRequest;
import com.todo.entity.Tag;
import com.todo.interceptor.AuthInterceptor;
import com.todo.service.TagService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * 标签控制器
 */
@io.swagger.v3.oas.annotations.tags.Tag(name = "标签管理")
@RestController
@RequestMapping("/api/tags")
@RequiredArgsConstructor
public class TagController {
    
    private final TagService tagService;
    
    @Operation(summary = "获取标签列表")
    @GetMapping
    public Result<List<Tag>> getTags(HttpServletRequest request) {
        String userId = (String) request.getAttribute(AuthInterceptor.USER_ID_ATTR);
        return Result.success(tagService.getTags(userId));
    }
    
    @Operation(summary = "新增标签")
    @PostMapping
    public Result<Tag> createTag(HttpServletRequest request, 
            @Valid @RequestBody TagRequest tagRequest) {
        String userId = (String) request.getAttribute(AuthInterceptor.USER_ID_ATTR);
        return Result.success(tagService.createTag(userId, tagRequest));
    }
    
    @Operation(summary = "更新标签")
    @PutMapping("/{id}")
    public Result<Tag> updateTag(HttpServletRequest request, 
            @PathVariable String id, 
            @Valid @RequestBody TagRequest tagRequest) {
        String userId = (String) request.getAttribute(AuthInterceptor.USER_ID_ATTR);
        return Result.success(tagService.updateTag(userId, id, tagRequest));
    }
    
    @Operation(summary = "删除标签")
    @DeleteMapping("/{id}")
    public Result<Void> deleteTag(HttpServletRequest request, @PathVariable String id) {
        String userId = (String) request.getAttribute(AuthInterceptor.USER_ID_ATTR);
        tagService.deleteTag(userId, id);
        return Result.success();
    }
}
