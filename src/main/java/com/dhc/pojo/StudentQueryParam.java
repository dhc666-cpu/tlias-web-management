package com.dhc.pojo;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class StudentQueryParam extends BaseQueryParam {
    private String name;
    private Integer gender;
    private Integer clazzId;
    private String phone;
}
