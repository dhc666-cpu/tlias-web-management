package com.dhc.mapper;

import com.dhc.pojo.Salary;
import com.dhc.pojo.SalaryQueryParam;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface SalaryMapper {
    // 插入薪资记录
    void insert(Salary salary);

    // 根据ID查询薪资记录
    Salary selectById(Integer id);

    // 根据员工ID和年月查询薪资记录
    Salary selectByEmpIdAndMonth(Integer empId, int year, int month);

    // 查询薪资记录列表
    List<Salary> selectList(SalaryQueryParam param);

    // 更新薪资记录
    void update(Salary salary);

    // 删除薪资记录
    void deleteById(Integer id);

    // 批量删除薪资记录
    void deleteByIds(List<Integer> ids);
}