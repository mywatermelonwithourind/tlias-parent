package com.itheima.service;

import com.itheima.entity.PageBean;

public interface OperateLogService {
    PageBean logPage(Integer page, Integer pageSize);
}
