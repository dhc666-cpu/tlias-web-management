package com.dhc.pojo;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
public class EmpQueryParam extends BaseQueryParam {
    private String name;// 姓名
    private Integer gender;// 性别
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate begin;//入职日期-开始
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate end;//入职日期-结束

}
