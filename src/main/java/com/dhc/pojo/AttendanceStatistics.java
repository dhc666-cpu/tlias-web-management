package com.dhc.pojo;

import lombok.Data;

@Data
public class AttendanceStatistics {
    private Integer totalDays; // 总天数
    private Integer normalDays; // 正常天数
    private Integer lateDays; // 迟到天数
    private Integer earlyLeaveDays; // 早退天数
    private Integer absentDays; // 缺勤天数
    private Integer leaveDays; // 请假天数
    private double attendanceRate; // 出勤率
}