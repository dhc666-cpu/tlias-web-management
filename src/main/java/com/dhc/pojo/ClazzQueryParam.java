package com.dhc.pojo;

import lombok.Data;

import java.time.LocalDate;

@Data
public class ClazzQueryParam {
    private Integer page = 1;
    private Integer pageSize = 10;
    private String name;
    private LocalDate begin;
    private LocalDate end;
}
