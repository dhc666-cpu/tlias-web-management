package com.dhc.pojo;

import lombok.Data;
import java.time.LocalDate;

@Data
public class AttendanceQueryParam {
    private Integer page = 1;
    private Integer pageSize = 10;
    private Integer empId;
    private LocalDate beginDate;
    private LocalDate endDate;
    private String status;
}