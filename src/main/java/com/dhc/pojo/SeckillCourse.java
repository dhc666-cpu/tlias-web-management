package com.dhc.pojo;



import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SeckillCourse {
    private Integer id;
    private Integer courseId;
    private Integer seckillStock;
    private Integer seckillCount;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    
    private String courseName;
    private String teacherName;
}
