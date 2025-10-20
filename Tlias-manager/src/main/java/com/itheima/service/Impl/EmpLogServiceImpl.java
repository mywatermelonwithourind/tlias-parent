package com.itheima.service.Impl;

import com.itheima.entity.EmpLog;
import com.itheima.mapper.EmpLogMapper;
import com.itheima.service.EmpLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EmpLogServiceImpl implements EmpLogService {
    @Autowired
    private EmpLogMapper empLogMapper;
    /*
    插入操作日志
     */
    @Transactional(propagation= Propagation.REQUIRES_NEW)
    @Override
    public void insert(EmpLog empLog) {
        empLogMapper.insert(empLog);
    }
}
