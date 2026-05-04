package com.dhc.mapper;

import com.dhc.pojo.Course;
import com.dhc.pojo.CourseQueryParam;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface CourseMapper {
    /*
    * 条件分页查询课程列表
    * */
    List<Course> page(CourseQueryParam courseQueryParam);

    /*
    * 根据ID查询课程详情
    * */
    @Select("select c.*, e.name teacher_name from course c left join emp e on c.teacher_id = e.id where c.id = #{id}")
    Course getById(Integer id);

    /*
    * 新增课程
    * */
    @Insert("insert into course(name, teacher_id, type, capacity, enrolled_count, start_time, end_time, " +
            "classroom, schedule, credit, description, status, create_time, update_time) " +
            "values(#{name}, #{teacherId}, #{type}, #{capacity}, #{enrolledCount}, #{startTime}, #{endTime}, " +
            "#{classroom}, #{schedule}, #{credit}, #{description}, #{status}, #{createTime}, #{updateTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(Course course);

    /*
    * 修改课程
    * */
    @Update("update course set name=#{name}, teacher_id=#{teacherId}, type=#{type}, capacity=#{capacity}, " +
            "start_time=#{startTime}, end_time=#{endTime}, classroom=#{classroom}, schedule=#{schedule}, " +
            "credit=#{credit}, description=#{description}, status=#{status}, update_time=#{updateTime} " +
            "where id=#{id}")
    void update(Course course);

    /*
    * 删除课程
    * */
    @Delete("delete from course where id = #{id}")
    void deleteById(Integer id);

    /*
    * 批量删除课程
    * */
    void deleteByIds(List<Integer> ids);

    /*
    * 增加已选人数
    * */
    @Update("update course set enrolled_count = enrolled_count + 1, version = version + 1 " +
            "where id = #{courseId} and enrolled_count < capacity")
    int incrementEnrolledCount(Integer courseId);

    @Update("update course set enrolled_count = enrolled_count - 1, version = version + 1 " +
            "where id = #{courseId} and enrolled_count > 0")
    int decrementEnrolledCount(Integer courseId);

    /*
    * 查询可选的选修课列表
    * */
    List<Course> getAvailableElectives();
}