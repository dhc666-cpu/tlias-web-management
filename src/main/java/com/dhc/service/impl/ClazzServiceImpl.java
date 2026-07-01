package com.dhc.service.impl;

import com.dhc.mapper.ClazzMapper;
import com.dhc.pojo.Clazz;
import com.dhc.pojo.ClazzQueryParam;
import com.dhc.pojo.PageResult;
import com.dhc.service.ClazzService;
import com.dhc.utils.PageUtils;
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
        PageResult<Clazz> result = PageUtils.paginate(clazzQueryParam, () -> clazzMapper.page(clazzQueryParam));
        result.getRows().forEach(this::calculateStatus);
        return result;
    }

    /*
    * 根据ID查询班级详情
    * */
    @Override
    public Clazz getById(Integer id) {
        Clazz clazz = clazzMapper.getById(id);
        if(clazz != null){
            calculateStatus(clazz);
        }
        return clazz;
    }

    private void calculateStatus(Clazz clazz) {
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
