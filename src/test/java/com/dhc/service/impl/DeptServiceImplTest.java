package com.dhc.service.impl;

import com.dhc.mapper.DeptMapper;
import com.dhc.pojo.Dept;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeptServiceImplTest {

    @Mock
    private DeptMapper deptMapper;

    @InjectMocks
    private DeptServiceImpl deptService;

    @Test
    void findAll_returnsDeptList() {
        Dept dept1 = new Dept(1, "Engineering", LocalDateTime.now(), LocalDateTime.now());
        Dept dept2 = new Dept(2, "Marketing", LocalDateTime.now(), LocalDateTime.now());
        when(deptMapper.findAll()).thenReturn(Arrays.asList(dept1, dept2));

        List<Dept> result = deptService.findAll();

        assertEquals(2, result.size());
        assertEquals("Engineering", result.get(0).getName());
        verify(deptMapper).findAll();
    }

    @Test
    void findAll_returnsEmptyList() {
        when(deptMapper.findAll()).thenReturn(Collections.emptyList());

        List<Dept> result = deptService.findAll();

        assertTrue(result.isEmpty());
    }

    @Test
    void deleteById_callsMapper() {
        deptService.deleteById(1);

        verify(deptMapper).deleteById(1);
    }

    @Test
    void add_setsTimestampsAndCallsMapper() {
        Dept dept = new Dept();
        dept.setName("New Dept");

        deptService.add(dept);

        assertNotNull(dept.getCreateTime());
        assertNotNull(dept.getUpdateTime());
        verify(deptMapper).add(dept);
    }

    @Test
    void getInfo_returnsDept() {
        Dept dept = new Dept(1, "HR", LocalDateTime.now(), LocalDateTime.now());
        when(deptMapper.getInfo(1)).thenReturn(dept);

        Dept result = deptService.getInfo(1);

        assertNotNull(result);
        assertEquals("HR", result.getName());
    }

    @Test
    void getInfo_returnsNullWhenNotFound() {
        when(deptMapper.getInfo(999)).thenReturn(null);

        Dept result = deptService.getInfo(999);

        assertNull(result);
    }

    @Test
    void update_setsUpdateTimeAndCallsMapper() {
        Dept dept = new Dept();
        dept.setId(1);
        dept.setName("Updated Dept");

        deptService.update(dept);

        assertNotNull(dept.getUpdateTime());
        verify(deptMapper).update(dept);
    }
}
