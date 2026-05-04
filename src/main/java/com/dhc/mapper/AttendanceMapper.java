package com.dhc.mapper;

import com.dhc.pojo.Attendance;
import com.dhc.pojo.AttendanceQueryParam;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface AttendanceMapper {
    // 插入考勤记录
    void insert(Attendance attendance);

    // 根据ID查询考勤记录
    Attendance selectById(Integer id);

    // 根据员工ID和日期查询考勤记录
    Attendance selectByEmpIdAndDate(Integer empId, String date);

    // 查询考勤记录列表
    List<Attendance> selectList(AttendanceQueryParam param);

    // 更新考勤记录
    void update(Attendance attendance);

    // 删除考勤记录
    void deleteById(Integer id);

    // 批量删除考勤记录
    void deleteByIds(List<Integer> ids);
}