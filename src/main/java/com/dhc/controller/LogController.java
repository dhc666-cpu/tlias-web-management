package com.dhc.controller;

import com.dhc.anno.RequireRole;
import com.dhc.pojo.Log;
import com.dhc.pojo.PageResult;
import com.dhc.pojo.Result;
import com.dhc.service.LogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/*
* 日志
* */
@RestController
@RequireRole({1})
public class LogController {

    @Autowired
    private LogService logService;

    /*
    * 日志列表查询
    * */
    @GetMapping("/log/page")
    public Result list(Integer page , Integer pageSize){
        if(page == null){
            page = 1;
        }
        if(pageSize == null){
            pageSize = 10;
        }
        PageResult<Log> pageResult = logService.list(page,pageSize);
        return Result.success(pageResult);
    }
}
