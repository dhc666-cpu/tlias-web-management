package com.dhc.service;

import com.dhc.pojo.Attendance;
import com.dhc.pojo.AttendanceQueryParam;
import com.dhc.pojo.AttendanceStatistics;
import com.dhc.pojo.PageResult;

import java.time.LocalDate;
import java.util.List;

public interface AttendanceService {
    // 分页查询考勤记录
    PageResult<Attendance> page(AttendanceQueryParam param);

    // 打卡（上班/下班）
    void checkIn(Integer empId);
    void checkOut(Integer empId);

    // 获取员工某天的考勤记录
    Attendance getByEmpIdAndDate(Integer empId, LocalDate date);

    // 获取员工某月的考勤记录
    List<Attendance> getByEmpIdAndMonth(Integer empId, int year, int month);

    // 更新考勤记录
    void update(Attendance attendance);

    // 删除考勤记录
    void delete(List<Integer> ids);

    // 统计员工考勤情况
    AttendanceStatistics getStatistics(Integer empId, int year, int month);
}