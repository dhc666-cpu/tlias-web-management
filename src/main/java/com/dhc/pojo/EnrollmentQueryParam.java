package com.dhc.pojo;



import lombok.Data;

@Data
public class EnrollmentQueryParam {
    private Integer page = 1;
    private Integer pageSize = 10;
    private Integer studentId; // 学生ID
    private Integer courseId; // 课程ID
    private Integer status; // 状态
}
