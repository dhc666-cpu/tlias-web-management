package com.dhc.service;

import com.dhc.pojo.Log;
import com.dhc.pojo.PageResult;

public interface LogService {
    PageResult<Log> list(Integer page, Integer pageSize);
}
