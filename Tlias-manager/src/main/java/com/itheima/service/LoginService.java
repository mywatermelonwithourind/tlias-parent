package com.itheima.service;

import com.itheima.entity.Emp;
import com.itheima.entity.EmpLoginInfo;

public interface LoginService {
    /**
     * 登录业务逻辑
     * @param emp
     * @return
     */
    public EmpLoginInfo login(Emp emp);
}
