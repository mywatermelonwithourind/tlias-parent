package com.itheima.controller;

import com.itheima.entity.Result;
import com.itheima.service.AIService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/ai")
public class AIController {

    @Autowired
    private AIService aiService;

    // 生成周报
    @GetMapping("/report")
    public Result generateReport() {
        String report = aiService.generateWeeklyReport();
        return Result.success(report);
    }

    // 智能对话
    @PostMapping("/chat")
    public Result chat(@RequestParam String question) {
        String answer = aiService.chat(question);
        return Result.success(answer);
    }
}