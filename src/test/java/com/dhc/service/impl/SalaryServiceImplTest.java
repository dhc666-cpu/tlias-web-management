package com.dhc.service.impl;

import com.dhc.mapper.SalaryMapper;
import com.dhc.pojo.Salary;
import com.dhc.service.RedisService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SalaryServiceImplTest {

    @Mock
    private SalaryMapper salaryMapper;

    @Mock
    private RedisService redisService;

    @InjectMocks
    private SalaryServiceImpl salaryService;

    @Test
    void calculateSalary_newSalary_createsRecord() {
        when(salaryMapper.selectByEmpIdAndMonth(1, 2024, 6)).thenReturn(null);

        salaryService.calculateSalary(1, 2024, 6);

        verify(salaryMapper).insert(argThat(salary -> {
            assertEquals(1, salary.getEmpId());
            assertEquals(2024, salary.getYear());
            assertEquals(6, salary.getMonth());
            assertEquals(5000.0, salary.getBasicSalary());
            assertEquals(7700.0, salary.getNetSalary());
            assertEquals("0", salary.getStatus());
            return true;
        }));
        verify(redisService).set(eq("salary:emp:1:month:2024-6"), any(Salary.class), eq(2592000L));
        verify(redisService).delete("salary:emp:1:year:2024");
    }

    @Test
    void calculateSalary_existingSalary_skips() {
        Salary existing = new Salary();
        existing.setId(1);
        when(salaryMapper.selectByEmpIdAndMonth(1, 2024, 6)).thenReturn(existing);

        salaryService.calculateSalary(1, 2024, 6);

        verify(salaryMapper, never()).insert(any());
    }

    @Test
    void getByEmpIdAndMonth_fromCache() {
        Salary cached = new Salary();
        cached.setId(1);
        cached.setEmpId(1);
        when(redisService.get("salary:emp:1:month:2024-6")).thenReturn(cached);

        Salary result = salaryService.getByEmpIdAndMonth(1, 2024, 6);

        assertNotNull(result);
        assertEquals(1, result.getEmpId());
        verify(salaryMapper, never()).selectByEmpIdAndMonth(anyInt(), anyInt(), anyInt());
    }

    @Test
    void getByEmpIdAndMonth_cacheMiss_queriesDb() {
        Salary dbSalary = new Salary();
        dbSalary.setId(1);
        dbSalary.setEmpId(2);
        when(redisService.get("salary:emp:2:month:2024-3")).thenReturn(null);
        when(salaryMapper.selectByEmpIdAndMonth(2, 2024, 3)).thenReturn(dbSalary);

        Salary result = salaryService.getByEmpIdAndMonth(2, 2024, 3);

        assertNotNull(result);
        verify(redisService).set(eq("salary:emp:2:month:2024-3"), eq(dbSalary), eq(2592000L));
    }

    @Test
    void getByEmpIdAndMonth_notInDbOrCache_returnsNull() {
        when(redisService.get(anyString())).thenReturn(null);
        when(salaryMapper.selectByEmpIdAndMonth(99, 2024, 1)).thenReturn(null);

        Salary result = salaryService.getByEmpIdAndMonth(99, 2024, 1);

        assertNull(result);
    }

    @Test
    void update_recalculatesNetSalary() {
        Salary salary = new Salary();
        salary.setId(1);
        salary.setEmpId(1);
        salary.setYear(2024);
        salary.setMonth(6);
        salary.setBasicSalary(6000.0);
        salary.setAllowances(1500.0);
        salary.setBonus(3000.0);
        salary.setOvertimePay(800.0);
        salary.setDeductions(1000.0);

        salaryService.update(salary);

        assertEquals(10300.0, salary.getNetSalary());
        assertNotNull(salary.getUpdateTime());
        verify(salaryMapper).update(salary);
        verify(redisService).set(eq("salary:emp:1:month:2024-6"), eq(salary), eq(2592000L));
        verify(redisService).delete("salary:emp:1:year:2024");
    }

    @Test
    void delete_callsMapperWithIds() {
        List<Integer> ids = Arrays.asList(1, 2);

        salaryService.delete(ids);

        verify(salaryMapper).deleteByIds(ids);
    }

    @Test
    void issueSalary_updatesStatusAndDate() {
        Salary salary = new Salary();
        salary.setId(1);
        salary.setEmpId(5);
        salary.setYear(2024);
        salary.setMonth(6);
        salary.setStatus("0");
        when(salaryMapper.selectById(1)).thenReturn(salary);

        salaryService.issueSalary(1);

        assertEquals("1", salary.getStatus());
        assertNotNull(salary.getIssueDate());
        verify(salaryMapper).update(salary);
    }

    @Test
    void issueSalary_notFound_doesNothing() {
        when(salaryMapper.selectById(999)).thenReturn(null);

        salaryService.issueSalary(999);

        verify(salaryMapper, never()).update(any());
    }

    @Test
    void batchIssueSalary_callsIssueSalaryForEach() {
        Salary s1 = new Salary();
        s1.setId(1);
        s1.setEmpId(1);
        s1.setYear(2024);
        s1.setMonth(6);
        Salary s2 = new Salary();
        s2.setId(2);
        s2.setEmpId(2);
        s2.setYear(2024);
        s2.setMonth(6);
        when(salaryMapper.selectById(1)).thenReturn(s1);
        when(salaryMapper.selectById(2)).thenReturn(s2);

        salaryService.batchIssueSalary(Arrays.asList(1, 2));

        verify(salaryMapper).update(s1);
        verify(salaryMapper).update(s2);
    }
}
