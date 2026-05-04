package com.dhc.controller;

import com.dhc.anno.RequireRole;
import com.dhc.pojo.Enrollment;
import com.dhc.pojo.EnrollmentQueryParam;
import com.dhc.pojo.PageResult;
import com.dhc.pojo.Result;
import com.dhc.service.EnrollmentService;
import com.dhc.utils.CurrentHolder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/enrollments")
public class EnrollmentController {

    @Autowired
    private EnrollmentService enrollmentService;

    /*
    * 条件分页查询选课记录（仅管理员/教师可使用）
    * */
    @GetMapping
    @RequireRole({1, 2, 3, 4, 5}) // 老师和管理员
    public Result page(EnrollmentQueryParam enrollmentQueryParam){
        log.info("条件分页查询选课记录：{}", enrollmentQueryParam);
        PageResult<Enrollment> enrollmentResult = enrollmentService.page(enrollmentQueryParam);
        return Result.success(enrollmentResult);
    }

    /*
    * 学生选课（只能学生访问）
    * */
    @PostMapping("/enroll")
    @RequireRole({6}) // 只有学生可以选课
    public Result enroll(@RequestBody Map<String, Integer> params){
        // 从ThreadLocal中获取当前登录的学生ID
        Integer studentId = CurrentHolder.getCurrentId();
        Integer courseId = params.get("courseId");
        
        log.info("学生{}尝试选择课程{}", studentId, courseId);
        
        try {
            enrollmentService.enroll(studentId, courseId);
            return Result.success("选课成功");
        } catch (RuntimeException e) {
            log.error("选课失败：{}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }
    /*@PostMapping("/enroll")
    @RequireRole({6})
    public Result enroll(@RequestBody Map<String, Integer> params){
        Integer studentId = params.get("studentId");
        Integer courseId = params.get("courseId");

        if (studentId == null || courseId == null) {
            return Result.error("参数不完整，需要 studentId 和 courseId");
        }

        log.info("学生{}尝试选择课程{}（免token验证模式）", studentId, courseId);

        try {
            enrollmentService.enroll(studentId, courseId);
            return Result.success("选课成功");
        } catch (RuntimeException e) {
            log.error("选课失败：{}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }*/

    /*
    * 学生退选（只能学生访问）
    * */
    @DeleteMapping("/withdraw/{enrollmentId}")
    @RequireRole({6}) // 只有学生可以退选
    public Result withdraw(@PathVariable Integer enrollmentId){
        Integer studentId = CurrentHolder.getCurrentId();
        log.info("学生{}尝试退选选课记录{}", studentId, enrollmentId);
        
        try {
            enrollmentService.withdraw(enrollmentId);
            return Result.success("退选成功");
        } catch (RuntimeException e) {
            log.error("退选失败：{}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    /*
    * 查询我的选课列表（学生专用）
    * */
    @GetMapping("/my-courses")
    @RequireRole({6}) // 只有学生可以查看自己的选课
    public Result getMyCourses(){
        Integer studentId = CurrentHolder.getCurrentId();
        log.info("查询学生{}的选课列表", studentId);
        List<Enrollment> enrollments = enrollmentService.getMyCourses(studentId);
        return Result.success(enrollments);
    }

    /*
    * 删除选课记录（管理员使用）
    * */
    @DeleteMapping("/{ids}")
    @RequireRole({1, 4}) // 只有班主任和教研主管可以删除
    public Result delete(@PathVariable List<Integer> ids){
        log.info("删除选课记录：{}", ids);
        enrollmentService.delete(ids);
        return Result.success();
    }




}