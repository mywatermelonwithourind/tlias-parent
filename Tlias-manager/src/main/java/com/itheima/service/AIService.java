package com.itheima.service;

import cn.hutool.http.HttpRequest;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.itheima.mapper.EmpMapper;
import com.itheima.mapper.OperateLogMapper;
import com.itheima.mapper.StudentMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AIService {

    @Autowired
    private StudentMapper studentMapper;
    @Autowired
    private EmpMapper empMapper;
    @Autowired
    private OperateLogMapper operateLogMapper; // 2. 注入 Mapper


    @Value("${ai.api.key}")
    private String apiKey;

    @Value("${ai.api.url}")
    private String apiUrl;

    /**
     * 生成智能周报
     */
    public String generateWeeklyReport() {
        // 1. 获取本周一的零点时间
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startOfWeek = now.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                .withHour(0).withMinute(0).withSecond(0);

        // 2. 查询真实数据库统计数据
        long studentCount = studentMapper.count();
        long empCount = empMapper.count();

        // 3. 统计本周动态数据
        // 本周新增学员：查 student 表 create_time
        int newStudentsThisWeek = studentMapper.countByCreateTimeAfter(startOfWeek);

        // 本周违纪次数：查 operate_log 表 method_name = 'violation'
        // 前提：你的 StudentController 中处理违纪的方法名确实叫 "violation"
        int violationsThisWeek = operateLogMapper.countViolationsAfter(startOfWeek);

        // 4. 构造 Prompt 发送给 AI
        String prompt = String.format(
                "你是一个专业的教务管理助手。请根据以下系统数据，写一份《本周教务管理工作总结与分析报告》。\n" +
                        "【数据概览】：\n" +
                        "- 目前系统总员工数：%d 人\n" +
                        "- 目前在读学员总数：%d 人\n" +
                        "- 本周新增学员：%d 人\n" +
                        "- 本周违纪发生次数：%d 次\n" +
                        "【要求】：\n" +
                        "1. 语气专业、客观。\n" +
                        "2. 分为“数据汇总”、“运营分析”、“改进建议”三个板块。\n" +
                        "3. 对违纪情况提出具体的管理建议。\n" +
                        "4. 使用 Markdown 格式输出。",
                empCount, studentCount, newStudentsThisWeek, violationsThisWeek
        );

        // 5. 调用大模型 API
        return callAI(prompt);
    }

    /**
     * 智能问答助手
     */
    public String chat(String userMessage) {
        // 可以在这里注入一些系统背景信息
        String systemPrompt = "你是由 Tlias 开发的智能教务助手。请简短、友善地回答用户关于教育管理的问题。";
        return callAI(systemPrompt + "\n用户问：" + userMessage);
    }

    // 通用调用方法
    private String callAI(String content) {
        // 构造请求体
        Map<String, Object> message = new HashMap<>();
        message.put("role", "user");
        message.put("content", content);

        Map<String, Object> body = new HashMap<>();
        body.put("model", "deepseek-chat"); // 确认模型名称正确
        body.put("messages", List.of(message));
        body.put("temperature", 0.7);

        try {
            // 发送 POST 请求
            String response = HttpRequest.post(apiUrl)
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Content-Type", "application/json")
                    .body(JSONUtil.toJsonStr(body))
                    .timeout(150000) // 设置超时时间为150秒，防止网络慢导致报错
                    .execute()
                    .body();

            // 🔴 关键调试：打印 API 返回的原始结果
            System.out.println("DeepSeek API 响应: " + response);

            // 解析返回结果
            JSONObject json = JSONUtil.parseObj(response);

            // 检查是否包含错误信息 (API返回错误时通常会有 "error" 字段)
            if (json.containsKey("error")) {
                String errorMsg = json.getJSONObject("error").getStr("message");
                return "AI 调用失败: " + errorMsg;
            }

            return json.getJSONArray("choices")
                    .getJSONObject(0)
                    .getJSONObject("message")
                    .getStr("content");

        } catch (Exception e) {
            // 🔴 关键调试：打印异常堆栈
            e.printStackTrace();
            return "系统异常: " + e.getMessage();
        }
    }
}