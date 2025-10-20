package com.itheima.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StudentParam {
    private String name; //姓名
    private Integer degree;//学历
    private Integer clazzId;//班级ID
    private Integer page=1;//当前页
    private Integer pageSize=10;//每页条数
}
