package com.dhc.service.impl;

import com.dhc.mapper.ClazzMapper;
import com.dhc.pojo.Clazz;
import com.dhc.pojo.ClazzQueryParam;
import com.dhc.pojo.PageResult;
import com.dhc.service.ClazzService;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ClazzServiceImpl implements ClazzService {

    @Autowired
    private ClazzMapper clazzMapper;

    /*
    * 条件分页查询班级信息
    * */
    @Override
    public PageResult<Clazz> page(ClazzQueryParam clazzQueryParam) {
        PageHelper.startPage(clazzQueryParam.getPage(), clazzQueryParam.getPageSize());
        List<Clazz> list = clazzMapper.page(clazzQueryParam);
        for (Clazz clazz : list) {
            LocalDate endDate = clazz.getEndDate();
            LocalDate beginDate = clazz.getBeginDate();
            if(LocalDate.now().isAfter(endDate)){
                clazz.setStatus("已结课");
            }else if(LocalDate.now().isBefore(beginDate)){
                clazz.setStatus("未开班");
            }else{
                clazz.setStatus("在读中");
            }
        }
        Page<Clazz> p = (Page<Clazz>) list;
        return new PageResult<Clazz>(p.getTotal(),p.getResult());
    }

    /*
    * 根据ID查询班级详情
    * */
    @Override
    public Clazz getById(Integer id) {
        Clazz clazz = clazzMapper.getById(id);
        if(clazz != null){
            LocalDate endDate = clazz.getEndDate();
            LocalDate beginDate = clazz.getBeginDate();
            if(LocalDate.now().isAfter(endDate)){
                clazz.setStatus("已结课");
            }else if(LocalDate.now().isBefore(beginDate)){
                clazz.setStatus("未开班");
            }else{
                clazz.setStatus("在读中");
            }
        }
        return clazz;
    }

    /*
    * 新增班级
    * */
    @Transactional
    @Override
    public void save(Clazz clazz) {
        clazz.setCreateTime(LocalDateTime.now());
        clazz.setUpdateTime(LocalDateTime.now());
        clazzMapper.insert(clazz);
    }

    /*
    * 修改班级
    * */
    @Transactional
    @Override
    public void update(Clazz clazz) {
        clazz.setUpdateTime(LocalDateTime.now());
        clazzMapper.update(clazz);
    }

    /*
    * 删除班级
    * */
    @Transactional
    @Override
    public void delete(List<Integer> ids) {
        clazzMapper.deleteByIds(ids);
    }
}
