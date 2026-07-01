package com.dhc.pojo;

import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
public class AttendanceQueryParam extends BaseQueryParam {
    private Integer empId;
    private LocalDate beginDate;
    private LocalDate endDate;
    private String status;
}