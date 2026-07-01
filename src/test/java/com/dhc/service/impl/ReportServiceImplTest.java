package com.dhc.service.impl;

import com.dhc.mapper.EmpMapper;
import com.dhc.pojo.JobOption;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReportServiceImplTest {

    @Mock
    private EmpMapper empMapper;

    @InjectMocks
    private ReportServiceImpl reportService;

    @Test
    void getEmpJobData_returnsJobOption() {
        Map<String, Object> row1 = new HashMap<>();
        row1.put("pos", "Lecturer");
        row1.put("num", 10);
        Map<String, Object> row2 = new HashMap<>();
        row2.put("pos", "Manager");
        row2.put("num", 3);
        when(empMapper.countEmpJobData()).thenReturn(Arrays.asList(row1, row2));

        JobOption result = reportService.getEmpJobData();

        assertNotNull(result);
        assertEquals(2, result.getJobList().size());
        assertEquals(2, result.getDataList().size());
        assertEquals("Lecturer", result.getJobList().get(0));
        assertEquals(10, result.getDataList().get(0));
    }

    @Test
    void getEmpJobData_emptyData() {
        when(empMapper.countEmpJobData()).thenReturn(Collections.emptyList());

        JobOption result = reportService.getEmpJobData();

        assertNotNull(result);
        assertTrue(result.getJobList().isEmpty());
        assertTrue(result.getDataList().isEmpty());
    }

    @Test
    void getEmpGenderData_returnsMapList() {
        Map<String, Object> male = new HashMap<>();
        male.put("name", "Male");
        male.put("value", 15);
        Map<String, Object> female = new HashMap<>();
        female.put("name", "Female");
        female.put("value", 10);
        when(empMapper.countEmpGenderData()).thenReturn(Arrays.asList(male, female));

        List<Map> result = reportService.getEmpGenderData();

        assertEquals(2, result.size());
        verify(empMapper).countEmpGenderData();
    }
}
