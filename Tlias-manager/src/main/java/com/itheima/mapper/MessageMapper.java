package com.itheima.mapper;

import com.itheima.entity.MessageBoard;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface MessageMapper {

    // 查询所有留言，按时间倒序
    @Select("select * from message_board order by create_time desc")
    List<MessageBoard> list();

    // 新增留言
    @Insert("insert into message_board(content, emp_id, emp_name, emp_image, create_time) " +
            "values(#{content}, #{empId}, #{empName}, #{empImage}, #{createTime})")
    void insert(MessageBoard msg);

    // 删除留言 (根据ID)
    @Delete("delete from message_board where id = #{id}")
    void deleteById(Integer id);

    //根据ID查询留言详情（用于判断作者）
    @Select("select * from message_board where id = #{id}")
    MessageBoard getById(Integer id);
}