package com.itheima.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MessageBoard {
    private Integer id;
    private String content;
    private Integer empId;
    private String empName;
    private String empImage;
    private LocalDateTime createTime;
}