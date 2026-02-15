package com.todo.init;

import com.todo.entity.DailySummary;
import com.todo.entity.Tag;
import com.todo.entity.Todo;
import com.todo.entity.User;
import com.todo.repository.DailySummaryRepository;
import com.todo.repository.TagRepository;
import com.todo.repository.TodoRepository;
import com.todo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

/**
 * 数据初始化器 - 初始化默认用户和示例数据
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    
    private final UserRepository userRepository;
    private final TagRepository tagRepository;
    private final TodoRepository todoRepository;
    private final DailySummaryRepository summaryRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    
    @Override
    public void run(String... args) {
        log.info("初始化系统数据...");
        
        // 初始化默认用户
        User adminUser = initDefaultUser();
        
        if (adminUser != null) {
            // 初始化示例标签
            List<Tag> tags = initSampleTags(adminUser.getId());
            
            // 初始化示例待办
            initSampleTodos(adminUser.getId(), tags);
            
            // 初始化示例小结
            initSampleSummaries(adminUser.getId());
        }
        
        log.info("系统数据初始化完成");
    }
    
    /**
     * 初始化默认用户
     */
    private User initDefaultUser() {
        if (!userRepository.existsByUsername("admin")) {
            User user = new User();
            user.setUsername("admin");
            user.setPassword(passwordEncoder.encode("admin123"));
            user.setCreatedAt(LocalDateTime.now());
            user.setUpdatedAt(LocalDateTime.now());
            user = userRepository.save(user);
            log.info("默认用户创建成功: admin/admin123");
            return user;
        }
        return userRepository.findByUsername("admin").orElse(null);
    }
    
    /**
     * 初始化示例标签
     */
    private List<Tag> initSampleTags(String userId) {
        // 检查是否已有标签
        if (!tagRepository.findByUserId(userId).isEmpty()) {
            return tagRepository.findByUserId(userId);
        }
        
        Tag workTag = createTag(userId, "工作", "#409EFF");
        Tag studyTag = createTag(userId, "学习", "#67C23A");
        Tag lifeTag = createTag(userId, "生活", "#E6A23C");
        Tag urgentTag = createTag(userId, "紧急", "#F56C6C");
        Tag ideaTag = createTag(userId, "想法", "#909399");
        
        log.info("示例标签创建成功: 5个标签");
        return Arrays.asList(workTag, studyTag, lifeTag, urgentTag, ideaTag);
    }
    
    private Tag createTag(String userId, String name, String color) {
        Tag tag = new Tag();
        tag.setUserId(userId);
        tag.setName(name);
        tag.setColor(color);
        tag.setCreatedAt(LocalDateTime.now());
        return tagRepository.save(tag);
    }
    
    /**
     * 初始化示例待办
     */
    private void initSampleTodos(String userId, List<Tag> tags) {
        // 检查是否已有待办
        if (todoRepository.countByUserIdAndDeleted(userId, false) > 0) {
            return;
        }
        
        LocalDateTime now = LocalDateTime.now();
        
        // 工作相关待办
        createTodo(userId, "完成项目需求文档", "整理并完善项目需求文档，包括功能描述和技术方案", 
                "IN_PROGRESS", "HIGH", LocalDate.now().plusDays(2), 
                Arrays.asList(tags.get(0).getId(), tags.get(3).getId()), now);
        
        createTodo(userId, "代码审查", "审查团队成员提交的PR，确保代码质量", 
                "NOT_STARTED", "MEDIUM", LocalDate.now().plusDays(3), 
                Arrays.asList(tags.get(0).getId()), now.minusHours(2));
        
        createTodo(userId, "周会准备", "准备本周工作汇报PPT", 
                "NOT_STARTED", "MEDIUM", LocalDate.now().plusDays(1), 
                Arrays.asList(tags.get(0).getId()), now.minusHours(5));
        
        // 学习相关待办
        createTodo(userId, "学习Spring Boot 3新特性", "阅读官方文档，了解Spring Boot 3的新功能和改进", 
                "IN_PROGRESS", "MEDIUM", LocalDate.now().plusDays(7), 
                Arrays.asList(tags.get(1).getId()), now.minusDays(1));
        
        createTodo(userId, "完成Vue3教程", "完成Vue3组合式API的学习", 
                "COMPLETED", "LOW", LocalDate.now().minusDays(1), 
                Arrays.asList(tags.get(1).getId()), now.minusDays(3));
        
        // 生活相关待办
        createTodo(userId, "购买生活用品", "牙膏、洗发水、纸巾等日常用品", 
                "NOT_STARTED", "LOW", LocalDate.now().plusDays(5), 
                Arrays.asList(tags.get(2).getId()), now.minusHours(8));
        
        createTodo(userId, "健身计划", "每周至少3次健身，保持身体健康", 
                "IN_PROGRESS", "MEDIUM", null, 
                Arrays.asList(tags.get(2).getId()), now.minusDays(2));
        
        // 紧急待办
        createTodo(userId, "修复线上Bug", "紧急修复用户反馈的登录问题", 
                "COMPLETED", "HIGH", LocalDate.now(), 
                Arrays.asList(tags.get(0).getId(), tags.get(3).getId()), now.minusHours(10));
        
        // 想法
        createTodo(userId, "开发个人博客", "使用Next.js开发个人技术博客", 
                "NOT_STARTED", "LOW", null, 
                Arrays.asList(tags.get(4).getId()), now.minusDays(5));
        
        createTodo(userId, "学习Docker和K8s", "深入学习容器化技术", 
                "NOT_STARTED", "MEDIUM", LocalDate.now().plusDays(14), 
                Arrays.asList(tags.get(1).getId(), tags.get(4).getId()), now.minusDays(4));
        
        log.info("示例待办创建成功: 10个待办");
    }
    
    private void createTodo(String userId, String title, String description, 
            String status, String priority, LocalDate dueDate, 
            List<String> tagIds, LocalDateTime createdAt) {
        Todo todo = new Todo();
        todo.setUserId(userId);
        todo.setTitle(title);
        todo.setDescription(description);
        todo.setStatus(status);
        todo.setPriority(priority);
        todo.setDueDate(dueDate);
        todo.setTagIds(tagIds);
        todo.setDeleted(false);
        todo.setRepeatType("NONE");
        todo.setCreatedAt(createdAt);
        todo.setUpdatedAt(createdAt);
        
        if ("COMPLETED".equals(status)) {
            todo.setCompletedAt(createdAt.plusHours(2));
        }
        
        todoRepository.save(todo);
    }
    
    /**
     * 初始化示例小结
     */
    private void initSampleSummaries(String userId) {
        LocalDate today = LocalDate.now();
        
        // 创建过去几天的小结（如果不存在）
        int created = 0;
        created += createSummaryIfNotExists(userId, today.minusDays(3), 5, 4, "今天效率很高，完成了大部分任务！");
        created += createSummaryIfNotExists(userId, today.minusDays(2), 4, 3, "有些任务需要延期，明天继续努力。");
        created += createSummaryIfNotExists(userId, today.minusDays(1), 6, 5, "项目进展顺利，团队协作很好。");
        
        if (created > 0) {
            log.info("示例小结创建成功: {}条小结", created);
        }
    }
    
    private int createSummaryIfNotExists(String userId, LocalDate date, int total, int completed, String summary) {
        // 检查是否已存在
        if (summaryRepository.findByUserIdAndSummaryDate(userId, date).isPresent()) {
            return 0;
        }
        
        DailySummary dailySummary = new DailySummary();
        dailySummary.setUserId(userId);
        dailySummary.setSummaryDate(date);
        dailySummary.setTotalCount(total);
        dailySummary.setCompletedCount(completed);
        dailySummary.setCompletionRate(total > 0 ? Math.round(completed * 100.0 / total * 100) / 100.0 : 0.0);
        dailySummary.setSummary(summary);
        dailySummary.setCreatedAt(date.atTime(22, 0));
        dailySummary.setUpdatedAt(date.atTime(22, 0));
        
        summaryRepository.save(dailySummary);
        return 1;
    }
}
