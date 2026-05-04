package com.dhc.mapper;

import com.dhc.pojo.Student;
import com.dhc.pojo.StudentQueryParam;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface StudentMapper {
    /*
     * 条件分页查询学生列表
     * */
    List<Student> page(StudentQueryParam studentQueryParam);

    /*
     * 根据ID查询学生详情
     * */
    @Select("select s.*,c.name clazz_name from student s left join clazz c on s.clazz_id = c.id where s.id = #{id}")
    Student getById(Integer id);

    /*
     * 新增学生
     * */
    @Insert("insert into student(name, no, password, gender, phone, id_card, is_college, address, degree, graduation_date, " +
            "clazz_id, violation_count, violation_score, create_time, update_time) " +
            "values(#{name}, #{no}, #{password}, #{gender}, #{phone}, #{idCard}, #{isCollege}, #{address}, #{degree}, " +
            "#{graduationDate}, #{clazzId}, #{violationCount}, #{violationScore}, #{createTime}, #{updateTime})")
    void insert(Student student);

    /*
     * 修改学生
     * */
    @Update("update student set name=#{name}, no=#{no}, password=#{password}, gender=#{gender}, phone=#{phone}, id_card=#{idCard}, " +
            "is_college=#{isCollege}, address=#{address}, degree=#{degree}, graduation_date=#{graduationDate}, " +
            "clazz_id=#{clazzId}, violation_count=#{violationCount}, violation_score=#{violationScore}, " +
            "update_time=#{updateTime} where id=#{id}")
    void update(Student student);

    /*
     * 删除学生
     * */
    @Delete("delete from student where id = #{id}")
    void deleteById(Integer id);

    /*
     * 批量删除学生
     * */
    void deleteByIds(List<Integer> ids);

    /*
     * 根据学号和密码查询学生
     * */
    @Select("select id, name, no from student where no = #{no} and password = #{password}")
    Student selectByNoAndPassword(Student student);
}
