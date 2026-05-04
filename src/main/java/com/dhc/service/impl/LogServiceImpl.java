package com.dhc.service.impl;

import com.dhc.mapper.OperateLogMapper;
import com.dhc.pojo.Log;
import com.dhc.pojo.PageResult;
import com.dhc.service.LogService;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LogServiceImpl implements LogService {


    @Autowired
    private OperateLogMapper operateLogMapper;


    /*
    * 日志列表查询
    * */
    @Override
    public PageResult<Log> list(Integer page, Integer pageSize) {
        PageHelper.startPage(page, pageSize);

        List<Log> list = operateLogMapper.list();

        Page<Log> p = (Page<Log>) list;
        return new PageResult<Log>(p.getTotal(),p.getResult());
    }
}
