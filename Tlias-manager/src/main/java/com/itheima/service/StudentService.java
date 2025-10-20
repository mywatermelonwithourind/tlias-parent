package com.itheima.service;

import com.itheima.entity.PageBean;
import com.itheima.entity.Student;
import com.itheima.entity.StudentParam;

public interface StudentService {
    PageBean page(StudentParam studentParam);

    void delete(Integer[] ids);


    void save(Student student);

    Student getById(Integer id);

    void update(Student student);

    void add(Integer id, Integer score);
}
