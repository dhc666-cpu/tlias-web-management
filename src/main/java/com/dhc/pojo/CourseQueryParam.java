package com.dhc.pojo;



import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class CourseQueryParam extends BaseQueryParam {
    private String name; // 课程名称
    private Integer type; // 课程类型
    private Integer teacherId; // 教师ID
    private Integer status; // 状态
}
