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
    private MessageMapper messageMapper;

    @Value("${ai.api.key}")
    private String apiKey;

    @Value("${ai.api.url}")
    private String apiUrl;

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
     * 智能问答助手
     */
    public String chat(String userMessage) {
        StringBuilder dynamicData = new StringBuilder();

        // =========================================================
        // 1. 查员工
        // =========================================================
        if (containsAny(userMessage, "员工", "老师", "教职工", "是谁", "查人")) {
            List<Emp> empList = empMapper.listEmp(); // 假设这是全量
            if (empList != null && !empList.isEmpty()) {
                // 如果员工太多（比如超过100人），也可以稍微限制一下，这里暂定全量
                dynamicData.append("\n【员工列表】：").append(JSONUtil.toJsonStr(empList));
            }
        }

        // =========================================================
        // 2. 查班级
        // =========================================================
        if (containsAny(userMessage, "班级", "课程", "上课", "排课", "结课")) {
            List<Clazz> clazzList = clazzMapper.list();
            if (clazzList != null && !clazzList.isEmpty()) {
                dynamicData.append("\n【班级列表】：").append(JSONUtil.toJsonStr(clazzList));
            }
        }

        // =========================================================
        // 3. 查学员
        // =========================================================
        if (containsAny(userMessage, "学员", "学生", "同学", "查一下", "找一下", "查找", "出勤", "纪律", "管理", "名单")) {
            List<Student> studentList = studentMapper.list();

            if (studentList != null && !studentList.isEmpty()) {
                // 这样 AI 就能查到 ID 为 300+ 的新学员了
                // DeepSeek 的上下文窗口很大，几百条 JSON 数据（约 50KB-100KB）完全吃得消
                dynamicData.append("\n【学员列表(完整实时数据)】：").append(JSONUtil.toJsonStr(studentList));
            }
        }

        // =========================================================
        // 4. 查留言
        // =========================================================
        if (containsAny(userMessage, "留言", "通知", "消息", "公告", "信息")) {
            List<MessageBoard> msgList = messageMapper.list();

            if (msgList != null && !msgList.isEmpty()) {
                // 优化：留言记录可能很多且只有最新的有价值，限制为最新的 20 条
                if (msgList.size() > 20) {
                    msgList = msgList.subList(0, 20);
                }
                dynamicData.append("\n【留言记录(最新20条)】：").append(JSONUtil.toJsonStr(msgList));
            }
        }

        long studentCount = studentMapper.count();
        long empCount = empMapper.count();
        String today = LocalDate.now().toString();

        // =========================================================
        // 构造 Prompt
        // =========================================================
        String dataStr = dynamicData.toString();
        if (dataStr.isEmpty()) {
            dataStr = "（本次未触发特定数据查询，请基于通用知识回答）";
        }

        String systemPrompt = String.format(
                "你是由“学记”开发的 学记 智能教务助手。\n" +
                        "今天是：%s。\n" +
                        "你的任务是结合【系统数据库】现状，利用你的【通用管理知识】回答用户问题。\n\n" +
                        "【系统当前状态】\n" +
                        "学员总数：%d人，员工总数：%d人。\n" +
                        "%s\n" + // 注入动态 JSON
                        "\n【回答逻辑与要求】\n" +
                        "1. **事实查询类**：请严格基于提供的 JSON 数据回答。由于数据是实时的，请确保回答准确。\n" +
                        "2. **咨询建议类**：请结合 **通用管理方法** + **当前数据现状** 进行回答。\n" +
                        "3. **数据引用**：如果 JSON 中包含违纪分数字段，请重点关注分数较高的学员。\n",
                today,
                studentCount, empCount,
                dataStr
        );

        return callAI(systemPrompt + "\n【用户的问题】：" + userMessage);
    }

    private boolean containsAny(String text, String... keywords) {
        if (text == null) return false;
        for (String keyword : keywords) {
            if (text.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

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

    private String callAI(String content) {
        Map<String, Object> message = new HashMap<>();
        message.put("role", "user");
        message.put("content", content);

        Map<String, Object> body = new HashMap<>();
        body.put("model", "deepseek-chat");
        body.put("messages", List.of(message));
        body.put("temperature", 0.7);

        try {
            // 增加超时时间，因为全量学生列表 JSON 可能很大，传输和思考需要时间
            String response = HttpRequest.post(apiUrl)
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Content-Type", "application/json")
                    .body(JSONUtil.toJsonStr(body))
                    .timeout(180000) // 设置为 3 分钟，确保大包数据不超时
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