package com.itheima.mapper;

import com.itheima.entity.Student;
import com.itheima.entity.StudentParam;
import org.apache.ibatis.annotations.MapKey;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Mapper
public interface StudentMapper {

    /**
     * 分页查询学生信息
     * @param studentParam
     * @return
     */
    List<Student> page(StudentParam studentParam);


    /**
     * 删除数据
     * @param ids
     */
    void delete(Integer[] ids);

    void save(Student student);

    @Select("select * from student where id=#{id}")
    Student getById(Integer id);

    /**
     * 修改学生数据
     * @param student
     */
    void update(Student student);

    /**
     * 添加违纪次数
     * @param id
     * @param score
     */
    @Update("update student set violation_score = violation_score + #{score}, violation_count = violation_count + 1 where id = #{id}")
    void add(Integer id, Integer score);

    /**
     * 统计班级人数
     */
    @Select("select c.name cname , count(s.id) scount from clazz c  left join student s on s.clazz_id = c.id group by c.name order by count(s.id) desc ")
    List<Map<String,Object>> getStudentCount();

    /**
     * 统计学员学历
     */
    @MapKey("name")
    List<Map> countStudentDegreeData();

    @Select("select count(*) from student where clazz_id = #{id}")
    Integer countByClazzId(Integer id);
    /**
     * 统计各个学历的学员人数
     * 返回结果示例: [{"deg": 1, "total": 20}, {"deg": 4, "total": 50}]
     */
    @Select("select degree as \"degree\", count(*) as \"total\" from student group by degree")
    List<Map<String, Object>> studentDegreeData();

    @Select("select count(*) from student")
    long count();
    /**
     * 统计指定时间之后新增的学员数量
     */
    @Select("select count(*) from student where create_time >= #{beginTime}")
    Integer countByCreateTimeAfter(LocalDateTime beginTime);

    @Select("select * from student order by update_time desc")
    List<Student> list();
}
