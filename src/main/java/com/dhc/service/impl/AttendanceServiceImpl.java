package com.dhc.service.impl;

import com.dhc.config.RabbitMQConfig;
import com.dhc.mapper.AttendanceMapper;
import com.dhc.pojo.Attendance;
import com.dhc.pojo.AttendanceQueryParam;
import com.dhc.pojo.AttendanceStatistics;
import com.dhc.pojo.PageResult;
import com.dhc.service.AttendanceService;
import com.dhc.service.RedisService;
import com.dhc.utils.PageUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
@Slf4j
public class AttendanceServiceImpl implements AttendanceService {

    @Autowired
    private AttendanceMapper attendanceMapper;

    @Autowired
    private RedisService redisService;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    // 上班时间
    private static final LocalTime WORK_START_TIME = LocalTime.of(9, 0, 0);
    // 下班时间
    private static final LocalTime WORK_END_TIME = LocalTime.of(18, 0, 0);

    @Override
    public PageResult<Attendance> page(AttendanceQueryParam param) {
        return PageUtils.paginate(param, () -> attendanceMapper.selectList(param));
    }

    @Override
    @Transactional
    public void checkIn(Integer empId) {
        LocalDate today = LocalDate.now();
        LocalDateTime now = LocalDateTime.now();

        // 检查是否已经打卡
        Attendance attendance = attendanceMapper.selectByEmpIdAndDate(empId, today.toString());
        if (attendance == null) {
            // 新建考勤记录
            attendance = new Attendance();
            attendance.setEmpId(empId);
            attendance.setAttendanceDate(today);
            attendance.setCheckInTime(now);
            attendance.setCreateTime(now);
            attendance.setUpdateTime(now);

            // 判断是否迟到
            if (now.toLocalTime().isAfter(WORK_START_TIME)) {
                attendance.setStatus("2"); // 迟到
            } else {
                attendance.setStatus("1"); // 正常
            }

            attendanceMapper.insert(attendance);
        } else {
            // 更新打卡时间
            attendance.setCheckInTime(now);
            attendance.setUpdateTime(now);

            // 判断是否迟到
            if (now.toLocalTime().isAfter(WORK_START_TIME)) {
                attendance.setStatus("2"); // 迟到
            } else {
                attendance.setStatus("1"); // 正常
            }

            attendanceMapper.update(attendance);
        }

        refreshAttendanceCache(empId, today, attendance);
        sendAttendanceUpdateMessage(empId);

        log.info("员工 {} 上班打卡成功，时间：{}", empId, now);
    }

    @Override
    @Transactional
    public void checkOut(Integer empId) {
        LocalDate today = LocalDate.now();
        LocalDateTime now = LocalDateTime.now();

        // 检查是否已经打卡
        Attendance attendance = attendanceMapper.selectByEmpIdAndDate(empId, today.toString());
        if (attendance == null) {
            // 新建考勤记录（只打卡下班，视为缺勤）
            attendance = new Attendance();
            attendance.setEmpId(empId);
            attendance.setAttendanceDate(today);
            attendance.setCheckOutTime(now);
            attendance.setStatus("0"); // 缺勤
            attendance.setCreateTime(now);
            attendance.setUpdateTime(now);
            attendanceMapper.insert(attendance);
        } else {
            // 更新打卡时间
            attendance.setCheckOutTime(now);
            attendance.setUpdateTime(now);

            // 判断是否早退
            if (now.toLocalTime().isBefore(WORK_END_TIME)) {
                attendance.setStatus("3"); // 早退
            }

            attendanceMapper.update(attendance);
        }

        refreshAttendanceCache(empId, today, attendance);
        sendAttendanceUpdateMessage(empId);

        log.info("员工 {} 下班打卡成功，时间：{}", empId, now);
    }

    @Override
    public Attendance getByEmpIdAndDate(Integer empId, LocalDate date) {
        // 尝试从缓存获取
        String key = "attendance:emp:" + empId + ":date:" + date;
        Attendance attendance = (Attendance) redisService.get(key);
        if (attendance == null) {
            // 缓存未命中，从数据库查询
            attendance = attendanceMapper.selectByEmpIdAndDate(empId, date.toString());
            if (attendance != null) {
                // 存入缓存，设置过期时间为1天
                redisService.set(key, attendance, 86400);
            }
        }
        return attendance;
    }

    @Override
    public List<Attendance> getByEmpIdAndMonth(Integer empId, int year, int month) {
        // 尝试从缓存获取
        String key = "attendance:emp:" + empId + ":month:" + year + "-" + month;
        List<Attendance> attendanceList = (List<Attendance>) redisService.get(key);
        if (attendanceList == null) {
            // 缓存未命中，从数据库查询
            AttendanceQueryParam param = new AttendanceQueryParam();
            param.setEmpId(empId);
            // 构建月份的开始和结束日期
            LocalDate startDate = LocalDate.of(year, month, 1);
            LocalDate endDate = startDate.plusMonths(1).minusDays(1);
            param.setBeginDate(startDate);
            param.setEndDate(endDate);
            attendanceList = attendanceMapper.selectList(param);
            if (attendanceList != null && !attendanceList.isEmpty()) {
                // 存入缓存，设置过期时间为7天
                redisService.set(key, attendanceList, 604800);
            }
        }
        return attendanceList;
    }

    @Override
    @Transactional
    public void update(Attendance attendance) {
        attendance.setUpdateTime(LocalDateTime.now());
        attendanceMapper.update(attendance);

        refreshAttendanceCache(attendance.getEmpId(), attendance.getAttendanceDate(), attendance);
    }

    private void refreshAttendanceCache(Integer empId, LocalDate date, Attendance attendance) {
        String key = "attendance:emp:" + empId + ":date:" + date;
        redisService.set(key, attendance, 86400);
        String monthKey = "attendance:emp:" + empId + ":month:" + date.getYear() + "-" + date.getMonthValue();
        redisService.delete(monthKey);
        String statsKey = "attendance:statistics:emp:" + empId + ":month:" + date.getYear() + "-" + date.getMonthValue();
        redisService.delete(statsKey);
    }

    private void sendAttendanceUpdateMessage(Integer empId) {
        try {
            rabbitTemplate.convertAndSend(
                RabbitMQConfig.ATTENDANCE_EXCHANGE,
                RabbitMQConfig.ATTENDANCE_ROUTING_KEY,
                empId
            );
            log.info("考勤更新消息已发送到 RabbitMQ，员工ID：{}", empId);
        } catch (Exception e) {
            log.error("发送考勤更新消息失败", e);
        }
    }

    @Override
    @Transactional
    public void delete(List<Integer> ids) {
        attendanceMapper.deleteByIds(ids);
        // 实际项目中，应该遍历 ids，查询每个考勤记录，然后删除对应的缓存
    }

    @Override
    public AttendanceStatistics getStatistics(Integer empId, int year, int month) {
        // 尝试从缓存获取
        String key = "attendance:statistics:emp:" + empId + ":month:" + year + "-" + month;
        AttendanceStatistics statistics = (AttendanceStatistics) redisService.get(key);
        if (statistics == null) {
            // 缓存未命中，计算统计数据
            List<Attendance> attendanceList = getByEmpIdAndMonth(empId, year, month);
            statistics = new AttendanceStatistics();

            int totalDays = attendanceList.size();
            int normalDays = 0;
            int lateDays = 0;
            int earlyLeaveDays = 0;
            int absentDays = 0;
            int leaveDays = 0;

            for (Attendance attendance : attendanceList) {
                switch (attendance.getStatus()) {
                    case "0":
                        absentDays++;
                        break;
                    case "1":
                        normalDays++;
                        break;
                    case "2":
                        lateDays++;
                        break;
                    case "3":
                        earlyLeaveDays++;
                        break;
                    case "4":
                        leaveDays++;
                        break;
                }
            }

            statistics.setTotalDays(totalDays);
            statistics.setNormalDays(normalDays);
            statistics.setLateDays(lateDays);
            statistics.setEarlyLeaveDays(earlyLeaveDays);
            statistics.setAbsentDays(absentDays);
            statistics.setLeaveDays(leaveDays);

            // 计算出勤率
            if (totalDays > 0) {
                double rate = (double) (normalDays + lateDays + earlyLeaveDays + leaveDays) / totalDays * 100;
                statistics.setAttendanceRate(Math.round(rate * 100) / 100.0);
            }

            // 存入缓存，设置过期时间为30天
            redisService.set(key, statistics, 2592000);
        }
        return statistics;
    }
}