package com.dhc.service;

import com.dhc.pojo.Course;
import com.dhc.pojo.CourseQueryParam;
import com.dhc.pojo.PageResult;


import java.util.List;

public interface CourseService {
    /*
    * 条件分页查询课程列表
    * */
    PageResult<Course> page(CourseQueryParam courseQueryParam);

    /*
    * 根据ID查询课程详情
    * */
    Course getById(Integer id);

    /*
    * 新增课程
    * */
    void save(Course course);

    /*
    * 修改课程
    * */
    void update(Course course);

    /*
    * 删除课程
    * */
    void delete(List<Integer> ids);

    /*
    * 查询可选的选修课列表
    * */
    List<Course> getAvailableElectives();
}