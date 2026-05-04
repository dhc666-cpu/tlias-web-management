package com.dhc.pojo;



import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Enrollment {
    private Integer id; // 选课ID
    private Integer studentId; // 学生ID
    private Integer courseId; // 课程ID
    private LocalDateTime enrollTime; // 选课时间
    private Integer status; // 状态: 0-已退选, 1-已选课
    private BigDecimal score; // 成绩
    private LocalDateTime createTime; // 创建时间
    private LocalDateTime updateTime; // 更新时间

    private String studentName; // 学生姓名
    private String courseName; // 课程名称
    private String teacherName; // 教师姓名
}
