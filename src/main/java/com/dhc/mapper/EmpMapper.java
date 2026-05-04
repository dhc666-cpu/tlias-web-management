package com.dhc.mapper;

import com.dhc.pojo.Emp;
import com.dhc.pojo.EmpQueryParam;
import com.dhc.pojo.JobOption;
import org.apache.ibatis.annotations.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/*
* 员工管理
* */

@Mapper
public interface EmpMapper {

    //---------------------原始分页查询实现--------------------------
    /*
    * 查询总记录数
    * */
    //@Select("select count(*) from emp left join dept on emp.dept_id = dept.id")
    //public Long count();


    /*
    * 分页查询
    * */
//    @Select("select emp.*,dept.name deptName from emp left join dept on emp.dept_id = dept.id " +
//            "order by emp.update_time desc limit #{start},#{pageSize}")
//    public List<Emp> list(Integer start,Integer pageSize);


    /*
    * 条件查询员工信息*/
    //@Select("select emp.*,dept.name deptName from emp left join dept on emp.dept_id = dept.id " +
            //"where emp.name like '%#{name}%' and emp.gender = #{gender} and emp.entry_date between #{begin} and #{end} order by emp.update_time desc ")
    public List<Emp> list(EmpQueryParam empQueryParam);


    /*
    * 新增员工基本信息
    * */
    @Options(useGeneratedKeys = true,keyProperty = "id")//获取生成的主键
    @Insert("insert into emp (username, name, gender, phone, job, salary, image, entry_date, dept_id, create_time, update_time) " +
            "values (#{username},#{name},#{gender},#{phone},#{job},#{salary},#{image},#{entryDate},#{deptId},#{createTime},#{updateTime})")
    void insert(Emp emp);

    /*
    * 根据Id删除员工信息
    * */
    void deleteByIds(List<Integer> ids);

    /*
    * 根据Id查询员工信息
    * */
    Emp getById(Integer id);

    /*
    * 修改员工信息
    * */
    void update(Emp emp);

    /*
    * 统计员工职位人数
    * */
    @MapKey("pos")
    List<Map<String,Object>> countEmpJobData();

    /*
    * 员工性别统计
    * */
    @MapKey("gender")
    List<Map> countEmpGenderData();

    /*
    * 根据用户名和密码查询用户信息
    * */
    @Select("select id,username,name,job from emp where username = #{username} and password = #{password}")
    Emp selectByUsernameAndPassword(Emp emp);
}
