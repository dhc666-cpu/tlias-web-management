package com.dhc.pojo;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class SalaryQueryParam extends BaseQueryParam {
    private Integer empId;
    private Integer year;
    private Integer month;
    private String status;
}