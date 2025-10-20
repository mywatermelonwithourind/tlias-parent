package com.itheima.service;

import com.itheima.entity.Emp;
import com.itheima.entity.EmpQueryParam;
import com.itheima.entity.PageBean;

import java.time.LocalDate;
import java.util.List;

public interface EmpService {
    PageBean page(EmpQueryParam param);

    void save(Emp emp);

    void delete(List<Integer> ids);

    Emp getById(Integer id);

    void update(Emp emp);

    List<Emp> list();

}
