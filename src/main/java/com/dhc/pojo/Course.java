package com.dhc.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Course {
    private Integer id; // 课程ID
    private String name; // 课程名称
    private Integer teacherId; // 授课教师ID
    private Integer type; // 课程类型: 1-必修, 2-选修
    private Integer capacity; // 课程容量
    private Integer enrolledCount; // 已选人数
    private LocalDateTime startTime; // 选课开始时间(选修课)
    private LocalDateTime endTime; // 选课结束时间(选修课)
    private String classroom; // 上课教室
    private String schedule; // 上课时间安排
    private BigDecimal credit; // 学分
    private String description; // 课程描述
    private Integer status; // 状态: 0-禁用, 1-启用
    private LocalDateTime createTime; // 创建时间
    private LocalDateTime updateTime; // 更新时间
    private Integer version; // 乐观锁版本号

    private String teacherName; // 教师姓名
}