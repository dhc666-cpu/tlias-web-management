package com.dhc.service;

import com.dhc.pojo.Clazz;
import com.dhc.pojo.ClazzQueryParam;
import com.dhc.pojo.PageResult;

import java.util.List;

public interface ClazzService {
    /*
    * 条件分页查询班级列表
    * */
    PageResult<Clazz> page(ClazzQueryParam clazzQueryParam);

    /*
    * 根据ID查询班级详情
    * */
    Clazz getById(Integer id);

    /*
    * 新增班级
    * */
    void save(Clazz clazz);

    /*
    * 修改班级
    * */
    void update(Clazz clazz);

    /*
    * 删除班级
    * */
    void delete(List<Integer> ids);
}
