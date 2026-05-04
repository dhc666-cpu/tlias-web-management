package com.dhc.pojo;

import lombok.Data;

@Data
public class SalaryQueryParam {
    private Integer page = 1;
    private Integer pageSize = 10;
    private Integer empId;
    private Integer year;
    private Integer month;
    private String status;
}