package com.itheima.service.Impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.itheima.entity.*;
import com.itheima.mapper.EmpExprMapper;
import com.itheima.mapper.EmpLogMapper;
import com.itheima.mapper.EmpMapper;
import com.itheima.service.EmpLogService;
import com.itheima.service.EmpService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class EmpServiceImpl implements EmpService {
    @Autowired
    private EmpMapper empMapper;
    @Autowired
    private EmpExprMapper empExprMapper;
    @Autowired
    private EmpLogService empLogService;

    @Override
    /*
    分页查询
     */
    public PageBean page(EmpQueryParam param) {
        //设置分页参数
        //分页只会对下面执行的sql生效
        PageHelper.startPage(param.getPage(), param.getPageSize());
        //调用mapper层查询数据
        List<Emp> empList = empMapper.list(param);
        Page p=(Page) empList;//强转对象page继承了arraylist
        //返回数据
        return new PageBean(p.getTotal(),p.getResult());
    }
    @Transactional //事务注解
    @Override
    public void save(Emp emp) {
        try {
            //1.保存员工的基本信息到emp表调用mapper方法
            emp.setPassword("123456");
            emp.setCreateTime(LocalDateTime.now());
            emp.setUpdateTime(LocalDateTime.now());
            empMapper.insert(emp);

            int id=emp.getId();
            log.info("保存员工信息成功，员工id为：{}",id);
            //2.保存员工的经理到emp_expr表调用mapper方法
            //关联员工id
            List<EmpExpr> exprList = emp.getExprList();

            if(exprList != null && !exprList.isEmpty()){
                emp.getExprList().forEach(expr->{
                    expr.setEmpId(id);
                });
                empExprMapper.insertExpr(exprList);
            }

        } finally {
            //无论新增成功与否都需要添加操作日志
            EmpLog empLog=new EmpLog();
            empLog.setOperateTime(LocalDateTime.now());
            empLog.setInfo("插入员工信息："+emp.getUsername());
            empLogService.insert(empLog);
        }
    }

    /*
    删除员工
     */
    @Transactional
    @Override
    public void delete(List<Integer> ids) {
        try {
            //1.删除员工的基本信息
            empMapper.delete(ids);
            //2.删除员工的经历信息
            empExprMapper.delete(ids);
        } finally {
            //3.添加操作日志
            EmpLog empLog=new EmpLog();
            empLog.setOperateTime(LocalDateTime.now());
            empLog.setInfo("删除员工信息："+ids);
            empLogService.insert(empLog);
        }

    }
    /*
    数据回显
     */
    @Override
    public Emp getById(Integer id) {
        //1.查询员工的基本信息
        Emp emp = empMapper.getById(id);
        //2.查询员工的经历信息
        List<EmpExpr> exprList = empExprMapper.getById(id);
        emp.setExprList(exprList);
        return emp;
    }
    /*
    修改员工
     */
    @Transactional
    @Override
    public void update(Emp emp) {
        try {
            //1.修改员工的基本信息
            emp.setUpdateTime(LocalDateTime.now());
            empMapper.update(emp);
            //2.修改员工的经历信息
            //删除原有的经历信息后再添加新的经历信息
            empExprMapper.delete(new ArrayList<Integer>(){{add(emp.getId());}});
            List<EmpExpr> exprList = emp.getExprList();
            if(exprList != null && !exprList.isEmpty()){
                emp.getExprList().forEach(expr->{
                    expr.setEmpId(emp.getId());
                });
                empExprMapper.insertExpr(exprList);
            }


        } finally {
            //3.添加操作日志
            EmpLog empLog=new EmpLog();
            empLog.setOperateTime(LocalDateTime.now());
            empLog.setInfo("修改员工信息："+emp.getUsername());
            empLogService.insert(empLog);
        }
    }

    /**
     * 查询所有员工
     * @return
     */
    @Override
    public List<Emp> list() {
        return empMapper.listEmp();
    }
}
