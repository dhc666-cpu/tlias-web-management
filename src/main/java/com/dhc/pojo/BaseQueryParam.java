package com.dhc.pojo;

import lombok.Data;

@Data
public class BaseQueryParam {
    private Integer page = 1;
    private Integer pageSize = 10;
}
