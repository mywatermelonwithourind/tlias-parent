package com.itheima.service;

import cn.hutool.http.HttpRequest;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.itheima.entity.Clazz;
import com.itheima.entity.Emp;
import com.itheima.entity.MessageBoard;
import com.itheima.entity.Student;
import com.itheima.mapper.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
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
    private OperateLogMapper operateLogMapper;
    @Autowired
    private ClazzMapper clazzMapper;
    @Autowired
    private MessageMapper messageMapper; // ✅ 注入留言 Mapper

    @Value("${ai.api.key}")
    private String apiKey;

    @Value("${ai.api.url}")
    private String apiUrl;

    // 静态知识库
    private static final String SYSTEM_KNOWLEDGE_BASE = """
            【软件基本信息】
            - 软件名称：学记 智能学习辅助系统
            - 技术架构：Spring Boot + Vue3
            
            【核心功能】
            1. 班级学员管理：支持增删改查及违纪处理。
            2. 部门员工管理：管理组织架构及员工信息。
            3. 数据驾驶舱：全屏展示统计图表。
            4. 教务留言板：发布内部通知。
            5. AI 助手：支持自然语言查询系统数据。
            """;

    /**
     * 智能问答助手 (全能版：支持查人、查课、查学员、查留言)
     */
    public String chat(String userMessage) {
        StringBuilder dynamicData = new StringBuilder();

        // =========================================================
        // 1. 关键词检测 & 动态数据挂载
        // =========================================================

        // --- A. 查员工 ---
        if (containsAny(userMessage, "员工", "老师", "教职工", "是谁", "查人")) {
            List<Emp> empList = empMapper.listEmp();
            dynamicData.append("\n【系统实时员工列表】：\n").append(JSONUtil.toJsonStr(empList));
        }

        // --- B. 查班级/课程 ---
        if (containsAny(userMessage, "班级", "课程", "上课", "排课", "结课")) {
            List<Clazz> clazzList = clazzMapper.list();
            dynamicData.append("\n【系统实时班级列表】：\n").append(JSONUtil.toJsonStr(clazzList));
        }

        // --- C. 查学员/学生 (新增) ---
        if (containsAny(userMessage, "学员", "学生", "同学", "查一下", "找一下","查找一下")) {
            // 注意：如果数据量太大(如几千条)，建议只查 recent limit 50 或者根据名字模糊查
            // 这里为了演示效果，查询全部 (300条 JSON 大约 50KB，DeepSeek 可以处理)
            List<Student> studentList = studentMapper.list();
            dynamicData.append("\n【系统实时学员列表】：\n").append(JSONUtil.toJsonStr(studentList));
        }

        // --- D. 查留言/通知 (新增) ---
        if (containsAny(userMessage, "留言", "通知", "消息", "公告", "说什么","信息")) {
            List<MessageBoard> msgList = messageMapper.list();
            dynamicData.append("\n【系统留言板记录】：\n").append(JSONUtil.toJsonStr(msgList));
        }

        // 基础统计
        long studentCount = studentMapper.count();
        long empCount = empMapper.count();
        String today = LocalDate.now().toString();

        // =========================================================
        // 2. 构造 Prompt
        // =========================================================
        String systemPrompt = String.format(
                "你是由“学记”开发的 学记 智能教务助手。\n" +
                        "今天是：%s。\n" +
                        "请根据【系统知识库】和【动态查询数据】回答用户问题。\n\n" +
                        "【系统知识库】\n%s\n" +
                        "【当前统计】\n- 学员总数：%d\n- 员工总数：%d\n" +
                        "%s\n" + // 注入动态 JSON
                        "\n【回答要求】\n" +
                        "1. 仔细检索 JSON 数据回答，如果找不到请说“未找到相关记录”。\n" +
                        "2. 对于学员性别：1代表男，2代表女。\n" +
                        "3. 对于学员学历：1初中, 2高中, 3大专, 4本科, 5硕士, 6博士。\n" + // 帮助AI理解字典值
                        "4. 严禁编造数据。",
                today,
                SYSTEM_KNOWLEDGE_BASE,
                studentCount, empCount,
                dynamicData.toString()
        );

        return callAI(systemPrompt + "\n【用户的问题】：" + userMessage);
    }

    /**
     * 辅助方法：判断字符串是否包含任意关键字
     */
    private boolean containsAny(String text, String... keywords) {
        if (text == null) return false;
        for (String keyword : keywords) {
            if (text.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 生成周报 (保持不变)
     */
    public String generateWeeklyReport() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startOfWeek = now.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                .withHour(0).withMinute(0).withSecond(0);

        long studentCount = studentMapper.count();
        long empCount = empMapper.count();
        int newStudentsThisWeek = studentMapper.countByCreateTimeAfter(startOfWeek);
        int violationsThisWeek = operateLogMapper.countViolationsAfter(startOfWeek);

        String prompt = String.format(
                "请写一份《本周教务管理工作总结与分析报告》。\n" +
                        "数据：员工%d人，学员%d人，本周新增%d人，违纪%d次。\n" +
                        "要求：Markdown格式，包含数据汇总、分析、建议。",
                empCount, studentCount, newStudentsThisWeek, violationsThisWeek
        );
        return callAI(prompt);
    }

    // 通用调用方法
    private String callAI(String content) {
        Map<String, Object> message = new HashMap<>();
        message.put("role", "user");
        message.put("content", content);

        Map<String, Object> body = new HashMap<>();
        body.put("model", "deepseek-chat");
        body.put("messages", List.of(message));
        body.put("temperature", 0.7);

        try {
            String response = HttpRequest.post(apiUrl)
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Content-Type", "application/json")
                    .body(JSONUtil.toJsonStr(body))
                    .timeout(150000)
                    .execute()
                    .body();

            JSONObject json = JSONUtil.parseObj(response);
            if (json.containsKey("error")) {
                return "AI 调用失败: " + json.getJSONObject("error").getStr("message");
            }
            return json.getJSONArray("choices").getJSONObject(0).getJSONObject("message").getStr("content");
        } catch (Exception e) {
            e.printStackTrace();
            return "系统异常：" + e.getMessage();
        }
    }
}