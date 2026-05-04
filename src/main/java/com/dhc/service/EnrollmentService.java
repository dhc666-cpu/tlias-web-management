package com.dhc.service;

import com.dhc.pojo.*;


import java.util.List;

public interface EnrollmentService {
    /*
    * 条件分页查询选课记录
    * */
    PageResult<Enrollment> page(EnrollmentQueryParam enrollmentQueryParam);

    /*
    * 学生选课
    * */
    void enroll(Integer studentId, Integer courseId);

    /*
    * 学生退选
    * */
    void withdraw(Integer enrollmentId);

    /*
    * 查询学生的选课列表
    * */
    List<Enrollment> getMyCourses(Integer studentId);

    /*
    * 删除选课记录
    * */
    void delete(List<Integer> ids);

    /*
    * 异步处理选课（由 RabbitMQ 消费者调用）
    * */
    void processEnrollInDB(Integer studentId, Integer courseId);

    //Result seckill(Integer courseId);
}