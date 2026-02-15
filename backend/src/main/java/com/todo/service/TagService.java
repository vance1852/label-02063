package com.todo.service;

import com.todo.dto.TagRequest;
import com.todo.entity.Tag;
import com.todo.exception.BusinessException;
import com.todo.repository.TagRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 标签服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TagService {
    
    private final TagRepository tagRepository;
    
    /**
     * 获取用户所有标签
     */
    public List<Tag> getTags(String userId) {
        return tagRepository.findByUserId(userId);
    }
    
    /**
     * 新增标签
     */
    public Tag createTag(String userId, TagRequest request) {
        if (tagRepository.existsByUserIdAndName(userId, request.getName())) {
            throw new BusinessException("标签名称已存在");
        }
        
        Tag tag = new Tag();
        tag.setName(request.getName());
        tag.setColor(request.getColor());
        tag.setUserId(userId);
        tag.setCreatedAt(LocalDateTime.now());
        
        tag = tagRepository.save(tag);
        log.info("新增标签: userId={}, tagId={}, name={}", userId, tag.getId(), tag.getName());
        
        return tag;
    }
    
    /**
     * 更新标签
     */
    public Tag updateTag(String userId, String id, TagRequest request) {
        Tag tag = tagRepository.findById(id)
                .orElseThrow(() -> new BusinessException("标签不存在"));
        
        if (!tag.getUserId().equals(userId)) {
            throw new BusinessException("无权修改该标签");
        }
        
        // 检查名称是否重复(排除自身)
        List<Tag> existingTags = tagRepository.findByUserId(userId);
        boolean nameExists = existingTags.stream()
                .anyMatch(t -> !t.getId().equals(id) && t.getName().equals(request.getName()));
        if (nameExists) {
            throw new BusinessException("标签名称已存在");
        }
        
        tag.setName(request.getName());
        tag.setColor(request.getColor());
        
        tag = tagRepository.save(tag);
        log.info("更新标签: userId={}, tagId={}", userId, id);
        
        return tag;
    }
    
    /**
     * 删除标签
     */
    public void deleteTag(String userId, String id) {
        Tag tag = tagRepository.findById(id)
                .orElseThrow(() -> new BusinessException("标签不存在"));
        
        if (!tag.getUserId().equals(userId)) {
            throw new BusinessException("无权删除该标签");
        }
        
        tagRepository.delete(tag);
        log.info("删除标签: userId={}, tagId={}", userId, id);
    }
}
