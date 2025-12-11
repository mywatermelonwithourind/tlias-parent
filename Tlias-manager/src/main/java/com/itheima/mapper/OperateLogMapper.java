package com.itheima.mapper;

import com.itheima.entity.OperateLog;
import com.itheima.entity.OperateLog;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface OperateLogMapper {

    //插入日志数据
    @Insert("insert into operate_log (operate_emp_id, operate_time, class_name, method_name, method_params, return_value, cost_time) " +
            "values (#{operateEmpId}, #{operateTime}, #{className}, #{methodName}, #{methodParams}, #{returnValue}, #{costTime});")
    public void insert(OperateLog log);

    //列表查询
    @Select("select t1.*, t2.name operateEmpName from operate_log t1, emp t2 where t1.operate_emp_id = t2.id")
    List<OperateLog> list();

    /**
     * 统计本周违纪操作次数
     * 逻辑：查询 operate_log 表中，方法名为 'violation' 且时间在由 beginTime 之后的记录
     */
    @Select("select count(*) from operate_log where method_name = 'violation' and operate_time >= #{beginTime}")
    Integer countViolationsAfter(LocalDateTime beginTime);



}
