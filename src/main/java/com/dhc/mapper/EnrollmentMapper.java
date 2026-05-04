package com.dhc.mapper;

import com.dhc.pojo.Enrollment;
import com.dhc.pojo.EnrollmentQueryParam;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface EnrollmentMapper {
    List<Enrollment> page(EnrollmentQueryParam enrollmentQueryParam);

    /*
    * 根据ID查询选课记录
    * */
    @Select("select en.*, s.name student_name, c.name course_name, e.name teacher_name " +
            "from enrollment en " +
            "left join student s on en.student_id = s.id " +
            "left join course c on en.course_id = c.id " +
            "left join emp e on c.teacher_id = e.id " +
            "where en.id = #{id}")
    Enrollment getById(Integer id);

    /*
    * 创建选课记录
    * */
    @Insert("insert into enrollment(student_id, course_id, enroll_time, status, create_time, update_time) " +
            "values(#{studentId}, #{courseId}, #{enrollTime}, #{status}, #{createTime}, #{updateTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(Enrollment enrollment);

    /*
    * 重新选课
    * */
    @Update("update enrollment set status = 1, enroll_time = #{enrollTime}, update_time = #{updateTime} " +
            "where student_id = #{studentId} and course_id = #{courseId}")
    void reEnroll(Enrollment enrollment);

    /*
    * 退选
    * */
    @Update("update enrollment set status = 0, update_time = #{updateTime} where id = #{id}")
    void withdraw(Enrollment enrollment);

    /*
    * 检查是否已经选过该课程
    * */
    @Select("select count(*) from enrollment where student_id = #{studentId} and course_id = #{courseId} and status = 1")
    int checkEnrolled(@Param("studentId") Integer studentId, @Param("courseId") Integer courseId);

    /*
    * 根据学生ID和课程ID查询选课记录
    * */
    @Select("select * from enrollment where student_id = #{studentId} and course_id = #{courseId}")
    Enrollment getByStudentAndCourse(@Param("studentId") Integer studentId, @Param("courseId") Integer courseId);

    /*
    * 统计课程的有效选课人数
    * */
    @Select("select count(*) from enrollment where course_id = #{courseId} and status = 1")
    int countByCourseIdAndStatus(@Param("courseId") Integer courseId, @Param("status") Integer status);

    /*
    * 根据学生ID查询选课记录
    * */
    List<Enrollment> getByStudentId(Integer studentId);

    /*
    * 批量删除选课记录
    * */
    void deleteByIds(List<Integer> ids);
}