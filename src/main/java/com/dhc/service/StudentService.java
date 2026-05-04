package com.dhc.service;

import com.dhc.pojo.PageResult;
import com.dhc.pojo.Student;
import com.dhc.pojo.StudentQueryParam;


import java.util.List;

public interface StudentService {
    /*
    * 条件分页查询学生列表
    * */
    PageResult<Student> page(StudentQueryParam studentQueryParam);

    /*
    * 根据ID查询学生详情
    * */
    Student getById(Integer id);

    /*
    * 新增学生
    * */
    void save(Student student);

    /*
    * 修改学生
    * */
    void update(Student student);

    /*
    * 删除学生
    * */
    void delete(List<Integer> ids);

    /*
    * 学生登录
    * */
    Student login(Student student);
}