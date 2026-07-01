package com.dhc.service.impl;

import com.dhc.mapper.OperateLogMapper;
import com.dhc.pojo.Log;
import com.dhc.pojo.PageResult;
import com.dhc.pojo.BaseQueryParam;
import com.dhc.service.LogService;
import com.dhc.utils.PageUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class LogServiceImpl implements LogService {


    @Autowired
    private OperateLogMapper operateLogMapper;


    /*
    * 日志列表查询
    * */
    @Override
    public PageResult<Log> list(Integer page, Integer pageSize) {
        BaseQueryParam param = new BaseQueryParam();
        param.setPage(page);
        param.setPageSize(pageSize);
        return PageUtils.paginate(param, () -> operateLogMapper.list());
    }
}
