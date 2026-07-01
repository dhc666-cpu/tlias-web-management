package com.dhc.controller;

import com.dhc.anno.RequireRole;
import com.dhc.pojo.Emp;
import com.dhc.pojo.EmpQueryParam;
import com.dhc.pojo.PageResult;
import com.dhc.pojo.Result;
import com.dhc.service.EmpService;
import com.dhc.service.RedisService;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.annotations.Delete;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

/*
* 员工管理
* */
@Slf4j
@RequestMapping("/emps")
@RestController
@RequireRole({1, 2, 3, 4, 5})
public class EmpController {

    @Autowired
    private EmpService empService;

    @Autowired
    private RedisService redisService;

    /*
    * 分页查询
    * */
    /*@GetMapping
    public Result page(@RequestParam(defaultValue = "1") Integer page,
                       @RequestParam(defaultValue = "10") Integer pageSize,
                       String name,
                       Integer gender,
                       @DateTimeFormat(pattern = "yyyy-MM-dd")LocalDate begin,
                       @DateTimeFormat(pattern = "yyyy-MM-dd")LocalDate end){
        log.info("分页查询：{},{},{},{},{},{}",page,pageSize,name,gender,begin,end);
        PageResult<Emp> pageResult = empService.page(page,pageSize,name,gender,begin,end);
        return Result.success(pageResult);
    }*/

    @GetMapping
    public Result page(EmpQueryParam empQueryParam){
        log.info("分页查询：{}",empQueryParam);
        PageResult<Emp> pageResult = empService.page(empQueryParam);
        return Result.success(pageResult);
    }

    /*
    * 新增员工
    * */
    @PostMapping
    public Result save(@RequestBody Emp emp){
        empService.save(emp);
        log.info("保存员工成功：{}",emp);
        return Result.success();
    }

    /*
    * 删除员工 - 数组
    * */
//    @DeleteMapping("/emps")
//    public Result delete(Integer[] ids){
//        log.info("删除员工信息：{}", Arrays.toString(ids));
//        empService.delete(ids);
//        return Result.success();
//    }


    /*
    * 删除员工 - 集合
    * */
    @DeleteMapping
    public Result delete(@RequestParam List<Integer> ids){
        log.info("删除员工信息：{}", ids);
        empService.delete(ids);
        return Result.success();
    }

    /*
    * 根据id查询员工信息
    * */
    @GetMapping("/{id}")
    public Result getInfo(@PathVariable Integer id){
        log.info("查询员工id：{}",id);
        Emp emp = empService.getInfo(id);
        if(emp != null){
            return Result.success(emp);
        }
        return Result.error("员工不存在");
    }

    /*
    * 修改员工信息
    * */
    @PutMapping
    public Result update(@RequestBody Emp emp){
        log.info("修改员工：{}",emp);
        empService.update(emp);
        return Result.success();
    }
}
