package com.dhc.pojo;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class Attendance {
    private Integer id;
    private Integer empId;
    private LocalDate attendanceDate;
    private LocalDateTime checkInTime;
    private LocalDateTime checkOutTime;
    private String status; // 0-缺勤, 1-正常, 2-迟到, 3-早退, 4-请假
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}