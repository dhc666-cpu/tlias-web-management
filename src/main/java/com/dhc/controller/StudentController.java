package com.dhc.controller;

import com.dhc.anno.RequireRole;
import com.dhc.pojo.PageResult;
import com.dhc.pojo.Result;
import com.dhc.pojo.Student;
import com.dhc.pojo.StudentQueryParam;
import com.dhc.service.StudentService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/students")
@RequireRole({1, 2, 3, 4, 5})
public class StudentController {

    @Autowired
    private StudentService studentService;

    /*
    * 条件分页查询学生列表
    * */
    @GetMapping
    public Result page(StudentQueryParam studentQueryParam){
        log.info("条件分页查询学生列表：{}", studentQueryParam);
        PageResult<Student> studentResult = studentService.page(studentQueryParam);
        return Result.success(studentResult);
    }

    /*
    * 根据ID查询学生详情
    * */
    @GetMapping("/{id}")
    public Result getById(@PathVariable Integer id){
        log.info("根据ID查询学生详情：{}", id);
        Student student = studentService.getById(id);
        if(student != null){
            return Result.success(student);
        }else{
            return Result.error("学生不存在");
        }
    }

    /*
    * 新增学生
    * */
    @PostMapping
    public Result save(@RequestBody Student student){
        log.info("新增学生：{}", student);
        studentService.save(student);
        return Result.success();
    }

    /*
    * 修改学生
    * */
    @PutMapping
    public Result update(@RequestBody Student student){
        log.info("修改学生：{}", student);
        studentService.update(student);
        return Result.success();
    }

    /*
    * 删除学生
    * */
    @DeleteMapping("/{ids}")
    public Result delete(@PathVariable List<Integer> ids){
        log.info("删除学生：{}", ids);
        studentService.delete(ids);
        return Result.success();
    }
}