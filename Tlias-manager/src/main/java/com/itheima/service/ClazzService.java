package com.itheima.service;

import com.itheima.entity.Clazz;
import com.itheima.entity.ClazzQueryParam;
import com.itheima.entity.PageBean;

import java.util.List;

public interface ClazzService {

    PageBean page(ClazzQueryParam clazzParam);

    void save(Clazz clazz);

    List<Clazz> list();

    Clazz getById(Integer id);

    void update(Clazz clazz);

    void delete(Integer id);
}
