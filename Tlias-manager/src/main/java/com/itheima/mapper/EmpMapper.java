package com.itheima.mapper;

import com.itheima.entity.Emp;
import com.itheima.entity.EmpQueryParam;
import org.apache.ibatis.annotations.MapKey;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface EmpMapper {

///*
//分页查询
// */
//    @Select("select e.*,d.name deptName from emp e left join dept d on e.dept_id = d.id limit #{page},#{pageSize}")
//    public List<Emp> getRows(Integer page,Integer pageSize);
///*
//查询总记录数
// */
//    @Select("select count(*) from emp")
//    public Long getTotal();

    /*
    列表查询
     */
//    @Select("select e.*,d.name deptName from emp e left join dept d on e.dept_id = d.id ")
    List<Emp> list(EmpQueryParam param);

    /*
    新新增员工
     */
   /* @Options(useGeneratedKeys=true,keyProperty="id")//获取主键的值并赋给id属性
    @Insert("insert into emp values (null,#{username},#{password},#{name},#{gender},#{phone}" +
            ",#{job},#{salary},#{image},#{entryDate},#{deptId},#{createTime},#{updateTime})")*/
    void insert(Emp emp);


    /**
     * 统计各职位员工人数
     * @return
     */
    @MapKey("pos")  //可以不加，不影响业务...
    List<Map> countByJob();

    @MapKey("name")
    List<Map> countByGender();
    /*
    删除员工
     */
    void delete(List<Integer> ids);

    /**
     * 统计各个职位的员工人数
     * 返回结果示例: [{"pos": 1, "total": 10}, {"pos": 2, "total": 5}]
     */
    @Select("select job as \"job\", count(*) as \"total\" from emp group by job")
    List<Map<String, Object>> countEmpJobData();

    /*
    查询员工信息
     */
    @Select("select * from emp where id=#{id}")
    Emp getById(Integer id);
    /**
     * 更新员工信息
     */
    void update(Emp emp);

    /**
     * 查询所有员工
     * @return
     */
    @Select("select * from emp")
    List<Emp> listEmp();

    @Select("select count(*) from emp")
    long count();

}
