package com.dhc.controller;

import com.dhc.anno.RequireRole;
import com.dhc.pojo.Course;
import com.dhc.pojo.CourseQueryParam;

import com.dhc.pojo.PageResult;
import com.dhc.pojo.Result;
import com.dhc.service.CourseService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/courses")
@RequireRole({1, 2, 3, 4, 5}) // 只允许老师和管理员访问（job=1~5）
public class CourseController {

    @Autowired
    private CourseService courseService;

    /*
    * 条件分页查询课程列表
    * */
    @GetMapping
    public Result page(CourseQueryParam courseQueryParam){
        log.info("条件分页查询课程列表：{}", courseQueryParam);
        PageResult<Course> courseResult = courseService.page(courseQueryParam);
        return Result.success(courseResult);
    }

    /*
    * 根据ID查询课程详情
    * */
    @GetMapping("/{id}")
    public Result getById(@PathVariable Integer id){
        log.info("根据ID查询课程详情：{}", id);
        Course course = courseService.getById(id);
        if(course != null){
            return Result.success(course);
        }else{
            return Result.error("课程不存在");
        }
    }

    /*
    * 新增课程（仅管理员和教研主管）
    * */
    @PostMapping
    @RequireRole({1, 4}) // 只有班主任和教研主管可以新增课程
    public Result save(@RequestBody Course course){
        log.info("新增课程：{}", course);
        courseService.save(course);
        return Result.success();
    }

    /*
    * 修改课程（仅管理员和教研主管）
    * */
    @PutMapping
    @RequireRole({1, 4})
    public Result update(@RequestBody Course course){
        log.info("修改课程：{}", course);
        courseService.update(course);
        return Result.success();
    }

    /*
    * 删除课程（仅管理员和教研主管）
    * */
    @DeleteMapping("/{ids}")
    @RequireRole({1, 4})
    public Result delete(@PathVariable List<Integer> ids){
        log.info("删除课程：{}", ids);
        courseService.delete(ids);
        return Result.success();
    }

    /*
    * 查询可选的选修课列表（学生也可以访问）
    * */
    @GetMapping("/electives/available")
    @RequireRole({1, 2, 3, 4, 5, 6}) // 所有人可查看
    public Result getAvailableElectives(){
        log.info("查询可选的选修课列表");
        List<Course> courses = courseService.getAvailableElectives();
        return Result.success(courses);
    }
}