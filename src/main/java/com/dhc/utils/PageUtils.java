package com.dhc.utils;

import com.dhc.pojo.BaseQueryParam;
import com.dhc.pojo.PageResult;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;

import java.util.List;
import java.util.function.Supplier;

public class PageUtils {

    private PageUtils() {
    }

    /**
     * Execute a paginated query using PageHelper.
     *
     * @param param  query parameter containing page and pageSize
     * @param query  the actual query to execute (should return the mapper result list)
     * @return       PageResult wrapping total count and row data
     */
    public static <T> PageResult<T> paginate(BaseQueryParam param, Supplier<List<T>> query) {
        PageHelper.startPage(param.getPage(), param.getPageSize());
        List<T> list = query.get();
        Page<T> p = (Page<T>) list;
        return new PageResult<>(p.getTotal(), p.getResult());
    }
}
