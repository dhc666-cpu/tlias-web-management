package com.dhc.pojo;



import lombok.Data;

@Data
public class CourseQueryParam {
    private Integer page = 1;
    private Integer pageSize = 10;
    private String name; // 课程名称
    private Integer type; // 课程类型
    private Integer teacherId; // 教师ID
    private Integer status; // 状态
}
