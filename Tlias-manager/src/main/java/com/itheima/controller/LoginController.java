package com.itheima.controller;

import com.itheima.entity.Emp;
import com.itheima.entity.EmpLoginInfo;
import com.itheima.entity.Result;
import com.itheima.service.LoginService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
public class LoginController {
    @Autowired
    private LoginService loginService;


    @PostMapping("/login")
    public Result login(@RequestBody Emp emp){
        log.info("参数：{}",emp);
        //调用登录业务逻辑
        EmpLoginInfo result = loginService.login(emp);
        if(result == null){
            return Result.error("用户名或密码错误");
        }
        return Result.success(result);
    }
}
