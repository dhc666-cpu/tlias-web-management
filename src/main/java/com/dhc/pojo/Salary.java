package com.dhc.pojo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Salary {
    private Integer id;
    private Integer empId;
    private int year;
    private int month;
    private double basicSalary; // 基本工资
    private double allowances; // 津贴
    private double bonus; // 奖金
    private double overtimePay; // 加班费
    private double deductions; // 扣除项
    private double netSalary; // 实发工资
    private String status; // 0-未发放, 1-已发放
    private LocalDateTime issueDate; // 发放日期
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}