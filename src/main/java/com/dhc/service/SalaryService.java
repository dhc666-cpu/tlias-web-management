package com.dhc.service;

import com.dhc.pojo.PageResult;
import com.dhc.pojo.Salary;
import com.dhc.pojo.SalaryQueryParam;

import java.util.List;

public interface SalaryService {
    // 分页查询薪资记录
    PageResult<Salary> page(SalaryQueryParam param);

    // 计算员工薪资
    void calculateSalary(Integer empId, int year, int month);

    // 批量计算薪资
    void batchCalculateSalary(int year, int month);

    // 获取员工某月的薪资记录
    Salary getByEmpIdAndMonth(Integer empId, int year, int month);

    // 获取员工某年的薪资记录
    List<Salary> getByEmpIdAndYear(Integer empId, int year);

    // 更新薪资记录
    void update(Salary salary);

    // 删除薪资记录
    void delete(List<Integer> ids);

    // 发放薪资
    void issueSalary(Integer id);

    // 批量发放薪资
    void batchIssueSalary(List<Integer> ids);
}