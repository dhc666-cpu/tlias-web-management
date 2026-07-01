package com.dhc.controller;

import com.dhc.anno.RequireRole;
import com.dhc.pojo.Result;
import com.dhc.pojo.Salary;
import com.dhc.pojo.SalaryQueryParam;
import com.dhc.service.SalaryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RequestMapping("/salary")
@RestController
@RequireRole({1, 2, 3, 4, 5})
public class SalaryController {

    @Autowired
    private SalaryService salaryService;

    /*
     * 分页查询薪资记录
     */
    @GetMapping
    public Result page(SalaryQueryParam param) {
        log.info("分页查询薪资记录：{}", param);
        return Result.success(salaryService.page(param));
    }

    /*
     * 计算员工薪资
     */
    @PostMapping("/calculate/{empId}/{year}/{month}")
    public Result calculateSalary(@PathVariable Integer empId, @PathVariable int year, @PathVariable int month) {
        log.info("计算员工 {} 在 {} 年 {} 月的薪资", empId, year, month);
        salaryService.calculateSalary(empId, year, month);
        return Result.success();
    }

    /*
     * 批量计算薪资
     */
    @PostMapping("/batch-calculate/{year}/{month}")
    public Result batchCalculateSalary(@PathVariable int year, @PathVariable int month) {
        log.info("批量计算 {} 年 {} 月的薪资", year, month);
        salaryService.batchCalculateSalary(year, month);
        return Result.success();
    }

    /*
     * 获取员工某月的薪资记录
     */
    @GetMapping("/emp/{empId}/{year}/{month}")
    public Result getByEmpIdAndMonth(@PathVariable Integer empId, @PathVariable int year, @PathVariable int month) {
        log.info("获取员工 {} 在 {} 年 {} 月的薪资记录", empId, year, month);
        Salary salary = salaryService.getByEmpIdAndMonth(empId, year, month);
        return Result.success(salary);
    }

    /*
     * 获取员工某年的薪资记录
     */
    @GetMapping("/emp/{empId}/{year}")
    public Result getByEmpIdAndYear(@PathVariable Integer empId, @PathVariable int year) {
        log.info("获取员工 {} 在 {} 年的薪资记录", empId, year);
        return Result.success(salaryService.getByEmpIdAndYear(empId, year));
    }

    /*
     * 更新薪资记录
     */
    @PutMapping
    public Result update(@RequestBody Salary salary) {
        log.info("更新薪资记录：{}", salary);
        salaryService.update(salary);
        return Result.success();
    }

    /*
     * 删除薪资记录
     */
    @DeleteMapping
    public Result delete(@RequestParam List<Integer> ids) {
        log.info("删除薪资记录：{}", ids);
        salaryService.delete(ids);
        return Result.success();
    }

    /*
     * 发放薪资
     */
    @PostMapping("/issue/{id}")
    public Result issueSalary(@PathVariable Integer id) {
        log.info("发放薪资：{}", id);
        salaryService.issueSalary(id);
        return Result.success();
    }

    /*
     * 批量发放薪资
     */
    @PostMapping("/batch-issue")
    public Result batchIssueSalary(@RequestParam List<Integer> ids) {
        log.info("批量发放薪资：{}", ids);
        salaryService.batchIssueSalary(ids);
        return Result.success();
    }
}