package com.todo.controller;

import com.todo.common.Result;
import com.todo.interceptor.AuthInterceptor;
import com.todo.service.DataService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * 数据管理控制器
 */
@Tag(name = "数据管理")
@RestController
@RequestMapping("/api/data")
@RequiredArgsConstructor
public class DataController {
    
    private final DataService dataService;
    
    @Operation(summary = "导出数据")
    @GetMapping("/export")
    public void exportData(
            HttpServletRequest request,
            HttpServletResponse response,
            @Parameter(description = "格式: excel/csv") @RequestParam(defaultValue = "excel") String format,
            @Parameter(description = "开始日期") 
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "结束日期") 
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) throws IOException {
        
        String userId = (String) request.getAttribute(AuthInterceptor.USER_ID_ATTR);
        String filename = "todo_export_" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        
        byte[] data;
        if ("csv".equals(format)) {
            data = dataService.exportToCsv(userId, startDate, endDate);
            response.setContentType("text/csv;charset=UTF-8");
            response.setHeader(HttpHeaders.CONTENT_DISPOSITION, 
                    "attachment; filename=\"" + filename + ".csv\"");
        } else {
            data = dataService.exportToExcel(userId, startDate, endDate);
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader(HttpHeaders.CONTENT_DISPOSITION, 
                    "attachment; filename=\"" + filename + ".xlsx\"");
        }
        
        response.getOutputStream().write(data);
        response.getOutputStream().flush();
    }
    
    @Operation(summary = "备份数据")
    @PostMapping("/backup")
    public void backup(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String userId = (String) request.getAttribute(AuthInterceptor.USER_ID_ATTR);
        String filename = "todo_backup_" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        
        byte[] data = dataService.backup(userId);
        
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION, 
                "attachment; filename=\"" + filename + ".json\"");
        response.getOutputStream().write(data);
        response.getOutputStream().flush();
    }
    
    @Operation(summary = "恢复数据")
    @PostMapping("/restore")
    public Result<Void> restore(HttpServletRequest request, 
            @RequestParam("file") MultipartFile file) {
        String userId = (String) request.getAttribute(AuthInterceptor.USER_ID_ATTR);
        dataService.restore(userId, file);
        return Result.success("数据恢复成功", null);
    }
}
