package com.todo.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.todo.entity.DailySummary;
import com.todo.entity.Tag;
import com.todo.entity.Todo;
import com.todo.exception.BusinessException;
import com.todo.repository.DailySummaryRepository;
import com.todo.repository.TagRepository;
import com.todo.repository.TodoRepository;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 数据导出/备份服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DataService {
    
    private final TodoRepository todoRepository;
    private final TagRepository tagRepository;
    private final DailySummaryRepository summaryRepository;
    
    private final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .configure(com.fasterxml.jackson.databind.DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    
    /**
     * 导出待办数据为Excel
     */
    public byte[] exportToExcel(String userId, LocalDate startDate, LocalDate endDate) {
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.atTime(23, 59, 59);
        
        List<Todo> todos = todoRepository.findByUserIdAndDeletedAndCreatedAtBetween(userId, false, start, end);
        List<Tag> tags = tagRepository.findByUserId(userId);
        
        try (Workbook workbook = new XSSFWorkbook()) {
            // 待办Sheet
            Sheet todoSheet = workbook.createSheet("待办事项");
            createTodoSheet(todoSheet, todos, tags);
            
            // 小计Sheet
            Sheet summarySheet = workbook.createSheet("每日小计");
            List<DailySummary> summaries = summaryRepository
                    .findByUserIdAndSummaryDateBetweenOrderBySummaryDateAsc(userId, startDate, endDate);
            createSummarySheet(summarySheet, summaries);
            
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            
            log.info("导出Excel: userId={}, todos={}, summaries={}", userId, todos.size(), summaries.size());
            return out.toByteArray();
            
        } catch (IOException e) {
            throw new BusinessException("导出失败: " + e.getMessage());
        }
    }
    
    /**
     * 导出待办数据为CSV
     */
    public byte[] exportToCsv(String userId, LocalDate startDate, LocalDate endDate) {
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.atTime(23, 59, 59);
        
        List<Todo> todos = todoRepository.findByUserIdAndDeletedAndCreatedAtBetween(userId, false, start, end);
        
        StringBuilder csv = new StringBuilder();
        csv.append("ID,标题,描述,状态,优先级,截止日期,创建时间,完成时间\n");
        
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        
        for (Todo todo : todos) {
            csv.append(String.format("\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\"\n",
                    todo.getId(),
                    escapeCsv(todo.getTitle()),
                    escapeCsv(todo.getDescription()),
                    getStatusText(todo.getStatus()),
                    getPriorityText(todo.getPriority()),
                    todo.getDueDate() != null ? todo.getDueDate().format(df) : "",
                    todo.getCreatedAt() != null ? todo.getCreatedAt().format(dtf) : "",
                    todo.getCompletedAt() != null ? todo.getCompletedAt().format(dtf) : ""
            ));
        }
        
        log.info("导出CSV: userId={}, todos={}", userId, todos.size());
        return csv.toString().getBytes();
    }
    
    /**
     * 备份数据为JSON
     */
    public byte[] backup(String userId) {
        BackupData data = new BackupData();
        data.setTodos(todoRepository.findByUserIdAndDeleted(userId, false, PageRequest.of(0, 10000)).getContent());
        data.setTags(tagRepository.findByUserId(userId));
        data.setSummaries(summaryRepository.findByUserIdAndSummaryDateBetweenOrderBySummaryDateAsc(
                userId, LocalDate.now().minusYears(1), LocalDate.now()));
        data.setBackupTime(LocalDateTime.now());
        
        try {
            byte[] json = objectMapper.writeValueAsBytes(data);
            log.info("备份数据: userId={}, todos={}, tags={}, summaries={}", 
                    userId, data.getTodos().size(), data.getTags().size(), data.getSummaries().size());
            return json;
        } catch (IOException e) {
            throw new BusinessException("备份失败: " + e.getMessage());
        }
    }
    
    /**
     * 从JSON恢复数据
     */
    public void restore(String userId, MultipartFile file) {
        try {
            BackupData data;
            try {
                data = objectMapper.readValue(file.getBytes(), BackupData.class);
            } catch (Exception e) {
                throw new BusinessException("备份文件格式不正确，请使用本系统导出的备份文件");
            }
            
            // 验证数据
            if (data.getTodos() == null && data.getTags() == null && data.getSummaries() == null) {
                throw new BusinessException("备份文件内容为空或格式不正确");
            }
            
            int tagsRestored = 0, todosRestored = 0, summariesRestored = 0;
            
            // 恢复标签 - 跳过同名标签
            if (data.getTags() != null) {
                List<Tag> existingTags = tagRepository.findByUserId(userId);
                for (Tag tag : data.getTags()) {
                    boolean exists = existingTags.stream().anyMatch(t -> t.getName().equals(tag.getName()));
                    if (!exists) {
                        tag.setId(null);
                        tag.setUserId(userId);
                        tagRepository.save(tag);
                        tagsRestored++;
                    }
                }
            }
            
            // 恢复待办
            if (data.getTodos() != null) {
                for (Todo todo : data.getTodos()) {
                    todo.setId(null);
                    todo.setUserId(userId);
                    todoRepository.save(todo);
                    todosRestored++;
                }
            }
            
            // 恢复小计 - 跳过已存在日期的小计
            if (data.getSummaries() != null) {
                for (DailySummary summary : data.getSummaries()) {
                    boolean exists = summaryRepository.findByUserIdAndSummaryDate(userId, summary.getSummaryDate()).isPresent();
                    if (!exists) {
                        summary.setId(null);
                        summary.setUserId(userId);
                        summaryRepository.save(summary);
                        summariesRestored++;
                    }
                }
            }
            
            log.info("恢复数据: userId={}, todos={}, tags={}, summaries={}", 
                    userId, todosRestored, tagsRestored, summariesRestored);
            
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("恢复数据失败", e);
            throw new BusinessException("备份文件格式不正确，请使用本系统导出的备份文件");
        }
    }
    
    private void createTodoSheet(Sheet sheet, List<Todo> todos, List<Tag> tags) {
        Row header = sheet.createRow(0);
        String[] headers = {"ID", "标题", "描述", "状态", "优先级", "截止日期", "创建时间", "完成时间"};
        for (int i = 0; i < headers.length; i++) {
            header.createCell(i).setCellValue(headers[i]);
        }
        
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        
        int rowNum = 1;
        for (Todo todo : todos) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(todo.getId());
            row.createCell(1).setCellValue(todo.getTitle());
            row.createCell(2).setCellValue(todo.getDescription() != null ? todo.getDescription() : "");
            row.createCell(3).setCellValue(getStatusText(todo.getStatus()));
            row.createCell(4).setCellValue(getPriorityText(todo.getPriority()));
            row.createCell(5).setCellValue(todo.getDueDate() != null ? todo.getDueDate().format(df) : "");
            row.createCell(6).setCellValue(todo.getCreatedAt() != null ? todo.getCreatedAt().format(dtf) : "");
            row.createCell(7).setCellValue(todo.getCompletedAt() != null ? todo.getCompletedAt().format(dtf) : "");
        }
        
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }
    }
    
    private void createSummarySheet(Sheet sheet, List<DailySummary> summaries) {
        Row header = sheet.createRow(0);
        String[] headers = {"日期", "待办总数", "已完成数", "完成率", "小结"};
        for (int i = 0; i < headers.length; i++) {
            header.createCell(i).setCellValue(headers[i]);
        }
        
        DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        
        int rowNum = 1;
        for (DailySummary summary : summaries) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(summary.getSummaryDate().format(df));
            row.createCell(1).setCellValue(summary.getTotalCount() != null ? summary.getTotalCount() : 0);
            row.createCell(2).setCellValue(summary.getCompletedCount() != null ? summary.getCompletedCount() : 0);
            row.createCell(3).setCellValue(summary.getCompletionRate() != null ? summary.getCompletionRate() + "%" : "0%");
            row.createCell(4).setCellValue(summary.getSummary() != null ? summary.getSummary() : "");
        }
        
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }
    }
    
    private String getStatusText(String status) {
        return switch (status) {
            case "NOT_STARTED" -> "未开始";
            case "IN_PROGRESS" -> "进行中";
            case "COMPLETED" -> "已完成";
            case "CANCELLED" -> "已取消";
            default -> status;
        };
    }
    
    private String getPriorityText(String priority) {
        return switch (priority) {
            case "HIGH" -> "高";
            case "MEDIUM" -> "中";
            case "LOW" -> "低";
            default -> priority;
        };
    }
    
    private String escapeCsv(String value) {
        if (value == null) return "";
        return value.replace("\"", "\"\"");
    }
    
    @Data
    public static class BackupData {
        private List<Todo> todos;
        private List<Tag> tags;
        private List<DailySummary> summaries;
        private LocalDateTime backupTime;
    }
}
