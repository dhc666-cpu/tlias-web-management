package com.dhc.service.impl;

import com.dhc.mapper.StudentMapper;
import com.dhc.pojo.Student;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentServiceImplTest {

    @Mock
    private StudentMapper studentMapper;

    @InjectMocks
    private StudentServiceImpl studentService;

    @Test
    void getById_returnsStudent() {
        Student student = new Student();
        student.setId(1);
        student.setName("Zhang San");
        student.setNo("S001");
        when(studentMapper.getById(1)).thenReturn(student);

        Student result = studentService.getById(1);

        assertNotNull(result);
        assertEquals("Zhang San", result.getName());
        assertEquals("S001", result.getNo());
    }

    @Test
    void getById_notFound_returnsNull() {
        when(studentMapper.getById(999)).thenReturn(null);

        Student result = studentService.getById(999);

        assertNull(result);
    }

    @Test
    void save_setsTimestampsAndCallsMapper() {
        Student student = new Student();
        student.setName("New Student");

        studentService.save(student);

        assertNotNull(student.getCreateTime());
        assertNotNull(student.getUpdateTime());
        verify(studentMapper).insert(student);
    }

    @Test
    void update_setsUpdateTimeAndCallsMapper() {
        Student student = new Student();
        student.setId(1);
        student.setName("Updated Student");

        studentService.update(student);

        assertNotNull(student.getUpdateTime());
        verify(studentMapper).update(student);
    }

    @Test
    void delete_callsMapperWithIds() {
        List<Integer> ids = Arrays.asList(1, 2, 3);

        studentService.delete(ids);

        verify(studentMapper).deleteByIds(ids);
    }

    @Test
    void login_successful_returnsStudent() {
        Student loginReq = new Student();
        loginReq.setNo("S001");
        loginReq.setPassword("123456");

        Student found = new Student();
        found.setId(1);
        found.setNo("S001");
        found.setName("Test Student");
        when(studentMapper.selectByNoAndPassword(loginReq)).thenReturn(found);

        Student result = studentService.login(loginReq);

        assertNotNull(result);
        assertEquals("Test Student", result.getName());
    }

    @Test
    void login_failed_returnsNull() {
        Student loginReq = new Student();
        loginReq.setNo("wrong");
        loginReq.setPassword("wrong");
        when(studentMapper.selectByNoAndPassword(loginReq)).thenReturn(null);

        Student result = studentService.login(loginReq);

        assertNull(result);
    }
}
