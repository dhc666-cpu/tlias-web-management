package com.dhc.controller;

import com.dhc.anno.RequireRole;
import com.dhc.pojo.Attendance;
import com.dhc.pojo.AttendanceQueryParam;
import com.dhc.pojo.AttendanceStatistics;
import com.dhc.pojo.Result;
import com.dhc.service.AttendanceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@RequestMapping("/attendance")
@RestController
@RequireRole({1, 2, 3, 4, 5})
public class AttendanceController {

    @Autowired
    private AttendanceService attendanceService;

    /*
     * 分页查询考勤记录
     */
    @GetMapping
    public Result page(AttendanceQueryParam param) {
        log.info("分页查询考勤记录：{}", param);
        return Result.success(attendanceService.page(param));
    }

    /*
     * 上班打卡
     */
    @PostMapping("/check-in")
    public Result checkIn(@RequestParam Integer empId) {
        log.info("员工上班打卡：{}", empId);
        attendanceService.checkIn(empId);
        return Result.success();
    }

    /*
     * 下班打卡
     */
    @PostMapping("/check-out")
    public Result checkOut(@RequestParam Integer empId) {
        log.info("员工下班打卡：{}", empId);
        attendanceService.checkOut(empId);
        return Result.success();
    }

    /*
     * 获取员工某天的考勤记录
     */
    @GetMapping("/emp/{empId}/date/{date}")
    public Result getByEmpIdAndDate(@PathVariable Integer empId, @PathVariable @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date) {
        log.info("获取员工 {} 在 {} 的考勤记录", empId, date);
        Attendance attendance = attendanceService.getByEmpIdAndDate(empId, date);
        return Result.success(attendance);
    }

    /*
     * 获取员工某月的考勤记录
     */
    @GetMapping("/emp/{empId}/month/{year}/{month}")
    public Result getByEmpIdAndMonth(@PathVariable Integer empId, @PathVariable int year, @PathVariable int month) {
        log.info("获取员工 {} 在 {} 年 {} 月的考勤记录", empId, year, month);
        List<Attendance> attendanceList = attendanceService.getByEmpIdAndMonth(empId, year, month);
        return Result.success(attendanceList);
    }

    /*
     * 更新考勤记录
     */
    @PutMapping
    public Result update(@RequestBody Attendance attendance) {
        log.info("更新考勤记录：{}", attendance);
        attendanceService.update(attendance);
        return Result.success();
    }

    /*
     * 删除考勤记录
     */
    @DeleteMapping
    public Result delete(@RequestParam List<Integer> ids) {
        log.info("删除考勤记录：{}", ids);
        attendanceService.delete(ids);
        return Result.success();
    }

    /*
     * 获取员工考勤统计
     */
    @GetMapping("/statistics/{empId}/{year}/{month}")
    public Result getStatistics(@PathVariable Integer empId, @PathVariable int year, @PathVariable int month) {
        log.info("获取员工 {} 在 {} 年 {} 月的考勤统计", empId, year, month);
        AttendanceStatistics statistics = attendanceService.getStatistics(empId, year, month);
        return Result.success(statistics);
    }
}
