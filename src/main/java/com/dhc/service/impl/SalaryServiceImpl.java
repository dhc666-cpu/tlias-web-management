package com.dhc.service.impl;

import com.dhc.mapper.SalaryMapper;
import com.dhc.pojo.PageResult;
import com.dhc.pojo.Salary;
import com.dhc.pojo.SalaryQueryParam;
import com.dhc.service.RedisService;
import com.dhc.service.SalaryService;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Slf4j
public class SalaryServiceImpl implements SalaryService {

    @Autowired
    private SalaryMapper salaryMapper;

    @Autowired
    private RedisService redisService;

    @Override
    public PageResult<Salary> page(SalaryQueryParam param) {
        // 设置分页参数
        PageHelper.startPage(param.getPage(), param.getPageSize());
        // 执行查询
        List<Salary> list = salaryMapper.selectList(param);
        // 解析查询结果并封装
        Page<Salary> p = (Page<Salary>) list;
        return new PageResult<>(p.getTotal(), p.getResult());
    }

    @Override
    @Transactional
    public void calculateSalary(Integer empId, int year, int month) {
        // 检查是否已经计算过薪资
        Salary existingSalary = salaryMapper.selectByEmpIdAndMonth(empId, year, month);
        if (existingSalary != null) {
            log.info("员工 {} 在 {} 年 {} 月的薪资已经计算过", empId, year, month);
            return;
        }

        // 模拟计算薪资
        // 这里应该根据实际业务逻辑计算，比如根据员工职级、考勤情况等
        double basicSalary = 5000.0; // 基本工资
        double allowances = 1000.0; // 津贴
        double bonus = 2000.0; // 奖金
        double overtimePay = 500.0; // 加班费
        double deductions = 800.0; // 扣除项
        double netSalary = basicSalary + allowances + bonus + overtimePay - deductions; // 实发工资

        // 创建薪资记录
        Salary salary = new Salary();
        salary.setEmpId(empId);
        salary.setYear(year);
        salary.setMonth(month);
        salary.setBasicSalary(basicSalary);
        salary.setAllowances(allowances);
        salary.setBonus(bonus);
        salary.setOvertimePay(overtimePay);
        salary.setDeductions(deductions);
        salary.setNetSalary(netSalary);
        salary.setStatus("0"); // 未发放
        salary.setCreateTime(LocalDateTime.now());
        salary.setUpdateTime(LocalDateTime.now());

        salaryMapper.insert(salary);

        // 存入缓存
        String key = "salary:emp:" + empId + ":month:" + year + "-" + month;
        redisService.set(key, salary, 2592000); // 30天过期
        // 删除年度缓存
        String yearKey = "salary:emp:" + empId + ":year:" + year;
        redisService.delete(yearKey);

        log.info("员工 {} 在 {} 年 {} 月的薪资计算完成", empId, year, month);
    }

    @Override
    @Transactional
    public void batchCalculateSalary(int year, int month) {
        // 这里应该查询所有员工，然后逐个计算薪资
        // 为了简化，这里只做示例
        log.info("批量计算 {} 年 {} 月的薪资", year, month);
        // 实际实现时，应该查询所有员工，然后循环调用 calculateSalary 方法
    }

    @Override
    public Salary getByEmpIdAndMonth(Integer empId, int year, int month) {
        // 尝试从缓存获取
        String key = "salary:emp:" + empId + ":month:" + year + "-" + month;
        Salary salary = (Salary) redisService.get(key);
        if (salary == null) {
            // 缓存未命中，从数据库查询
            salary = salaryMapper.selectByEmpIdAndMonth(empId, year, month);
            if (salary != null) {
                // 存入缓存，设置过期时间为30天
                redisService.set(key, salary, 2592000);
            }
        }
        return salary;
    }

    @Override
    public List<Salary> getByEmpIdAndYear(Integer empId, int year) {
        // 尝试从缓存获取
        String key = "salary:emp:" + empId + ":year:" + year;
        List<Salary> salaryList = (List<Salary>) redisService.get(key);
        if (salaryList == null) {
            // 缓存未命中，从数据库查询
            SalaryQueryParam param = new SalaryQueryParam();
            param.setEmpId(empId);
            param.setYear(year);
            salaryList = salaryMapper.selectList(param);
            if (salaryList != null && !salaryList.isEmpty()) {
                // 存入缓存，设置过期时间为90天
                redisService.set(key, salaryList, 7776000);
            }
        }
        return salaryList;
    }

    @Override
    @Transactional
    public void update(Salary salary) {
        salary.setUpdateTime(LocalDateTime.now());
        // 重新计算实发工资
        double netSalary = salary.getBasicSalary() + salary.getAllowances() + salary.getBonus() + salary.getOvertimePay() - salary.getDeductions();
        salary.setNetSalary(netSalary);
        salaryMapper.update(salary);

        // 更新缓存
        String key = "salary:emp:" + salary.getEmpId() + ":month:" + salary.getYear() + "-" + salary.getMonth();
        redisService.set(key, salary, 2592000);
        // 删除年度缓存
        String yearKey = "salary:emp:" + salary.getEmpId() + ":year:" + salary.getYear();
        redisService.delete(yearKey);
    }

    @Override
    @Transactional
    public void delete(List<Integer> ids) {
        salaryMapper.deleteByIds(ids);
        // 实际项目中，应该遍历 ids，查询每个薪资记录，然后删除对应的缓存
    }

    @Override
    @Transactional
    public void issueSalary(Integer id) {
        Salary salary = salaryMapper.selectById(id);
        if (salary == null) {
            throw new IllegalArgumentException("薪资记录不存在，ID: " + id);
        }

        if ("1".equals(salary.getStatus())) {
            throw new IllegalArgumentException("薪资已发放，请勿重复操作，ID: " + id);
        }

        salary.setStatus("1"); // 已发放
        salary.setIssueDate(LocalDateTime.now());
        salary.setUpdateTime(LocalDateTime.now());
        salaryMapper.update(salary);

        // 更新缓存
        String key = "salary:emp:" + salary.getEmpId() + ":month:" + salary.getYear() + "-" + salary.getMonth();
        redisService.set(key, salary, 2592000);
        // 删除年度缓存
        String yearKey = "salary:emp:" + salary.getEmpId() + ":year:" + salary.getYear();
        redisService.delete(yearKey);

        log.info("薪资发放成功：ID = {}", id);
    }

    @Override
    @Transactional
    public void batchIssueSalary(List<Integer> ids) {
        int successCount = 0;
        int skipCount = 0;
        for (Integer id : ids) {
            try {
                issueSalary(id);
                successCount++;
            } catch (IllegalArgumentException e) {
                log.warn("跳过薪资发放，ID: {}，原因：{}", id, e.getMessage());
                skipCount++;
            }
        }
        log.info("批量发放薪资完成，总数：{}，成功：{}，跳过：{}", ids.size(), successCount, skipCount);
    }
}