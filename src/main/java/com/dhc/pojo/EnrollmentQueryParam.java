package com.dhc.pojo;



import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class EnrollmentQueryParam extends BaseQueryParam {
    private Integer studentId; // 学生ID
    private Integer courseId; // 课程ID
    private Integer status; // 状态
}
