package com.itheima.controller;

import com.itheima.entity.Result;
import com.itheima.mapper.EmpMapper;
import com.itheima.mapper.StudentMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/datav")
public class DataVController {

    @Autowired
    private EmpMapper empMapper;
    @Autowired
    private StudentMapper studentMapper;

    @GetMapping("/index")
    public Result getIndexData() {
        Map<String, Object> data = new HashMap<>();

        // 1. 核心指标卡
        data.put("totalEmp", empMapper.count());
        data.put("totalStudent", studentMapper.count());
        data.put("todayFlow", 128 + (int)(Math.random() * 50));
        data.put("riskCount", 3);

        // 2. 学员趋势
        data.put("studentTrend", Map.of(
                "months", Arrays.asList("1月", "2月", "3月", "4月", "5月", "6月"),
                "values", Arrays.asList(20, 32, 45, 50, 68, 85)
        ));

        // =========================================================
        // 3. 员工分布
        // =========================================================
        List<Map<String, Object>> empRawList = empMapper.countEmpJobData();
        List<Map<String, Object>> empDistribution = empRawList.stream().map(item -> {
            Integer job = (Integer) item.get("job");
            Long total = (Long) item.get("total");
            String name = getJobName(job);


            return Map.<String, Object>of("name", name, "value", total);
        }).collect(Collectors.toList());

        data.put("empDistribution", empDistribution);

        // =========================================================
        // 4. 学员学历构成
        // =========================================================
        List<Map<String, Object>> stuRawList = studentMapper.studentDegreeData();
        List<Map<String, Object>> degreeStats = stuRawList.stream().map(item -> {
            Integer degree = (Integer) item.get("degree");
            Long total = (Long) item.get("total");
            String name = getDegreeName(degree);


            return Map.<String, Object>of("name", name, "value", total);
        }).collect(Collectors.toList());

        data.put("degreeStats", degreeStats);

        return Result.success(data);
    }

    /**
     * 辅助方法：职位 ID 转名称
     */
    private String getJobName(Integer job) {
        if (job == null) return "未知";
        return switch (job) {
            case 1 -> "班主任";
            case 2 -> "讲师";
            case 3 -> "学工主管";
            case 4 -> "教研主管";
            case 5 -> "咨询师";
            case 6 -> "其他";
            default -> "未知";
        };
    }

    /**
     * 辅助方法：学历 ID 转名称
     */
    private String getDegreeName(Integer degree) {
        if (degree == null) return "未知";
        return switch (degree) {
            case 1 -> "初中";
            case 2 -> "高中";
            case 3 -> "大专";
            case 4 -> "本科";
            case 5 -> "硕士";
            case 6 -> "博士";
            default -> "未知";
        };
    }
}