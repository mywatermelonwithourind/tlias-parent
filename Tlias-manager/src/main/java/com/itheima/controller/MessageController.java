package com.itheima.controller;

import com.itheima.entity.Emp;
import com.itheima.entity.MessageBoard;
import com.itheima.entity.Result;
import com.itheima.mapper.MessageMapper;
import com.itheima.service.EmpService;
import com.itheima.utils.CurrentHolder; // 确保你有这个工具类获取当前登录ID
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/msg")
public class MessageController {

    @Autowired
    private MessageMapper messageMapper;
    @Autowired
    private EmpService empService;

    // 1. 查询列表
    @GetMapping
    public Result list() {
        List<MessageBoard> list = messageMapper.list();
        return Result.success(list);
    }

    // 2. 发布留言
    @PostMapping
    public Result add(@RequestBody MessageBoard msg) {
        // 获取当前登录员工ID
        Integer currentId = CurrentHolder.getCurrentId();

        // 查询员工详细信息 (为了获取姓名和头像)
        Emp emp = empService.getById(currentId);

        // 填充数据
        msg.setEmpId(currentId);
        msg.setEmpName(emp.getName());
        msg.setEmpImage(emp.getImage());
        msg.setCreateTime(LocalDateTime.now());

        messageMapper.insert(msg);
        return Result.success();
    }

    // 3. 删除留言 (增强版：带权限校验)
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Integer id) {
        // 1. 获取当前登录用户信息
        Integer currentId = CurrentHolder.getCurrentId();
        Emp currentEmp = empService.getById(currentId);

        // 2. 获取待删除的留言信息
        MessageBoard msg = messageMapper.getById(id);
        if (msg == null) {
            return Result.error("留言不存在");
        }

        // 3. 权限判断逻辑
        // 条件A: 是管理员 (账号是 admin 或 职位ID是4-教研主管)
        boolean isAdmin = "admin".equals(currentEmp.getUsername()) || (currentEmp.getJob() != null && currentEmp.getJob() == 4);

        // 条件B: 是留言的发布者本人
        boolean isAuthor = msg.getEmpId().equals(currentId);

        // 4. 执行操作
        if (isAdmin || isAuthor) {
            messageMapper.deleteById(id);
            return Result.success();
        } else {
            // 如果既不是管理员也不是作者，拒绝删除
            return Result.error("您无权删除他人留言");
        }
    }
}