package com.dhc.pojo;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
public class ClazzQueryParam extends BaseQueryParam {
    private String name;
    private LocalDate begin;
    private LocalDate end;
}
