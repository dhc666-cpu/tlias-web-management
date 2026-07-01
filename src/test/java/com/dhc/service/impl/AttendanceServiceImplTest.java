package com.dhc.service.impl;

import com.dhc.mapper.AttendanceMapper;
import com.dhc.pojo.Attendance;
import com.dhc.pojo.AttendanceQueryParam;
import com.dhc.pojo.AttendanceStatistics;
import com.dhc.service.RedisService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AttendanceServiceImplTest {

    @Mock
    private AttendanceMapper attendanceMapper;

    @Mock
    private RedisService redisService;

    @Mock
    private RabbitTemplate rabbitTemplate;

    @InjectMocks
    private AttendanceServiceImpl attendanceService;

    @Test
    void getByEmpIdAndDate_fromCache() {
        Attendance cached = new Attendance();
        cached.setId(1);
        cached.setEmpId(10);
        LocalDate date = LocalDate.of(2024, 6, 15);
        when(redisService.get("attendance:emp:10:date:" + date)).thenReturn(cached);

        Attendance result = attendanceService.getByEmpIdAndDate(10, date);

        assertNotNull(result);
        assertEquals(10, result.getEmpId());
        verify(attendanceMapper, never()).selectByEmpIdAndDate(anyInt(), anyString());
    }

    @Test
    void getByEmpIdAndDate_cacheMiss_queriesDb() {
        LocalDate date = LocalDate.of(2024, 6, 15);
        Attendance dbAttendance = new Attendance();
        dbAttendance.setId(1);
        dbAttendance.setEmpId(10);
        when(redisService.get(anyString())).thenReturn(null);
        when(attendanceMapper.selectByEmpIdAndDate(10, date.toString())).thenReturn(dbAttendance);

        Attendance result = attendanceService.getByEmpIdAndDate(10, date);

        assertNotNull(result);
        verify(redisService).set(eq("attendance:emp:10:date:" + date), eq(dbAttendance), eq(86400L));
    }

    @Test
    void getByEmpIdAndDate_notFound_returnsNull() {
        LocalDate date = LocalDate.of(2024, 6, 15);
        when(redisService.get(anyString())).thenReturn(null);
        when(attendanceMapper.selectByEmpIdAndDate(10, date.toString())).thenReturn(null);

        Attendance result = attendanceService.getByEmpIdAndDate(10, date);

        assertNull(result);
    }

    @Test
    void getStatistics_calculatesCorrectly() {
        Attendance normal1 = new Attendance();
        normal1.setStatus("1");
        Attendance normal2 = new Attendance();
        normal2.setStatus("1");
        Attendance late = new Attendance();
        late.setStatus("2");
        Attendance earlyLeave = new Attendance();
        earlyLeave.setStatus("3");
        Attendance absent = new Attendance();
        absent.setStatus("0");
        Attendance leave = new Attendance();
        leave.setStatus("4");

        List<Attendance> attendanceList = Arrays.asList(normal1, normal2, late, earlyLeave, absent, leave);

        when(redisService.get(startsWith("attendance:statistics:"))).thenReturn(null);
        when(redisService.get(startsWith("attendance:emp:"))).thenReturn(null);
        when(attendanceMapper.selectList(any(AttendanceQueryParam.class))).thenReturn(attendanceList);

        AttendanceStatistics stats = attendanceService.getStatistics(1, 2024, 6);

        assertEquals(6, stats.getTotalDays());
        assertEquals(2, stats.getNormalDays());
        assertEquals(1, stats.getLateDays());
        assertEquals(1, stats.getEarlyLeaveDays());
        assertEquals(1, stats.getAbsentDays());
        assertEquals(1, stats.getLeaveDays());
        // rate = (2+1+1+1)/6 * 100 = 83.33
        assertEquals(83.33, stats.getAttendanceRate(), 0.01);
    }

    @Test
    void getStatistics_emptyList_zeroRate() {
        when(redisService.get(anyString())).thenReturn(null);
        when(attendanceMapper.selectList(any(AttendanceQueryParam.class))).thenReturn(Collections.emptyList());

        AttendanceStatistics stats = attendanceService.getStatistics(1, 2024, 6);

        assertEquals(0, stats.getTotalDays());
        assertEquals(0.0, stats.getAttendanceRate());
    }

    @Test
    void getStatistics_fromCache() {
        AttendanceStatistics cached = new AttendanceStatistics();
        cached.setTotalDays(20);
        cached.setNormalDays(18);
        when(redisService.get("attendance:statistics:emp:1:month:2024-6")).thenReturn(cached);

        AttendanceStatistics result = attendanceService.getStatistics(1, 2024, 6);

        assertEquals(20, result.getTotalDays());
        verify(attendanceMapper, never()).selectList(any());
    }

    @Test
    void update_setsUpdateTimeAndInvalidatesCache() {
        Attendance attendance = new Attendance();
        attendance.setId(1);
        attendance.setEmpId(5);
        attendance.setAttendanceDate(LocalDate.of(2024, 6, 15));

        attendanceService.update(attendance);

        assertNotNull(attendance.getUpdateTime());
        verify(attendanceMapper).update(attendance);
        verify(redisService).set(eq("attendance:emp:5:date:2024-06-15"), eq(attendance), eq(86400L));
        verify(redisService).delete("attendance:emp:5:month:2024-6");
        verify(redisService).delete("attendance:statistics:emp:5:month:2024-6");
    }

    @Test
    void delete_callsMapperWithIds() {
        List<Integer> ids = Arrays.asList(1, 2, 3);

        attendanceService.delete(ids);

        verify(attendanceMapper).deleteByIds(ids);
    }

    @Test
    void getByEmpIdAndMonth_fromCache() {
        List<Attendance> cached = Arrays.asList(new Attendance(), new Attendance());
        when(redisService.get("attendance:emp:1:month:2024-6")).thenReturn(cached);

        List<Attendance> result = attendanceService.getByEmpIdAndMonth(1, 2024, 6);

        assertEquals(2, result.size());
        verify(attendanceMapper, never()).selectList(any());
    }

    @Test
    void getByEmpIdAndMonth_cacheMiss_queriesDb() {
        Attendance a1 = new Attendance();
        a1.setStatus("1");
        when(redisService.get("attendance:emp:1:month:2024-6")).thenReturn(null);
        when(attendanceMapper.selectList(any(AttendanceQueryParam.class))).thenReturn(Arrays.asList(a1));

        List<Attendance> result = attendanceService.getByEmpIdAndMonth(1, 2024, 6);

        assertEquals(1, result.size());
        verify(redisService).set(eq("attendance:emp:1:month:2024-6"), anyList(), eq(604800L));
    }
}
