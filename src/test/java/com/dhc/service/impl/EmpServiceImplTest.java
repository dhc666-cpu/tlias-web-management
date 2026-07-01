package com.dhc.service.impl;

import com.dhc.mapper.EmpExprMapper;
import com.dhc.mapper.EmpMapper;
import com.dhc.pojo.*;
import com.dhc.service.RedisService;
import com.dhc.utils.Mutex;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmpServiceImplTest {

    @Mock
    private EmpMapper empMapper;

    @Mock
    private EmpExprMapper empExprMapper;

    @Mock
    private RedisService redisService;

    @Mock
    private Mutex lock;

    @Mock
    private StringRedisTemplate stringRedisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    @InjectMocks
    private EmpServiceImpl empService;

    @Test
    void save_withNoExprList_onlyInsertsEmp() {
        Emp emp = new Emp();
        emp.setUsername("testUser");
        emp.setExprList(null);

        empService.save(emp);

        assertNotNull(emp.getCreateTime());
        assertNotNull(emp.getUpdateTime());
        verify(empMapper).insert(emp);
        verify(empExprMapper, never()).insertBatch(any());
    }

    @Test
    void save_withEmptyExprList_onlyInsertsEmp() {
        Emp emp = new Emp();
        emp.setUsername("testUser");
        emp.setExprList(Collections.emptyList());

        empService.save(emp);

        verify(empMapper).insert(emp);
        verify(empExprMapper, never()).insertBatch(any());
    }

    @Test
    void save_withExprList_insertsBoth() {
        EmpExpr expr = new EmpExpr();
        expr.setCompany("Test Corp");
        Emp emp = new Emp();
        emp.setId(10);
        emp.setUsername("testUser");
        emp.setExprList(Arrays.asList(expr));

        empService.save(emp);

        verify(empMapper).insert(emp);
        verify(empExprMapper).insertBatch(emp.getExprList());
        assertEquals(emp.getId(), expr.getEmpId());
    }

    @Test
    void delete_deletesBothEmpAndExpr() {
        List<Integer> ids = Arrays.asList(1, 2, 3);

        empService.delete(ids);

        verify(empMapper).deleteByIds(ids);
        verify(empExprMapper).deleteByEmpIds(ids);
    }

    @Test
    void update_updatesEmpAndExpr() {
        EmpExpr expr = new EmpExpr();
        expr.setCompany("New Corp");
        Emp emp = new Emp();
        emp.setId(5);
        emp.setExprList(Arrays.asList(expr));
        when(stringRedisTemplate.delete(anyString())).thenReturn(true);

        empService.update(emp);

        assertNotNull(emp.getUpdateTime());
        verify(empMapper).update(emp);
        verify(empExprMapper).deleteByEmpIds(Arrays.asList(5));
        verify(empExprMapper).insertBatch(emp.getExprList());
        verify(stringRedisTemplate).delete("emp:id:5");
    }

    @Test
    void update_withNoExprList_onlyUpdatesEmp() {
        Emp emp = new Emp();
        emp.setId(5);
        emp.setExprList(null);
        when(stringRedisTemplate.delete(anyString())).thenReturn(true);

        empService.update(emp);

        verify(empMapper).update(emp);
        verify(empExprMapper).deleteByEmpIds(Arrays.asList(5));
        verify(empExprMapper, never()).insertBatch(any());
    }

    @Test
    void login_successfulLogin_returnsLoginInfo() {
        Emp loginReq = new Emp();
        loginReq.setUsername("admin");
        loginReq.setPassword("123456");

        Emp foundEmp = new Emp();
        foundEmp.setId(1);
        foundEmp.setUsername("admin");
        foundEmp.setName("Administrator");
        foundEmp.setJob(1);

        when(empMapper.selectByUsernameAndPassword(loginReq)).thenReturn(foundEmp);

        LoginInfo result = empService.login(loginReq);

        assertNotNull(result);
        assertEquals(1, result.getId());
        assertEquals("admin", result.getUsername());
        assertEquals("Administrator", result.getName());
        assertNotNull(result.getToken());
        verify(redisService).set(eq("token:1"), anyString(), eq(24L * 60 * 60));
    }

    @Test
    void login_failedLogin_returnsNull() {
        Emp loginReq = new Emp();
        loginReq.setUsername("wrong");
        loginReq.setPassword("wrong");

        when(empMapper.selectByUsernameAndPassword(loginReq)).thenReturn(null);

        LoginInfo result = empService.login(loginReq);

        assertNull(result);
        verify(redisService, never()).set(anyString(), any(), anyLong());
    }

    @Test
    void getInfo_fromRedisCache_returnsEmp() {
        when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
        String empJson = "{\"id\":1,\"username\":\"test\",\"name\":\"Test User\"}";
        when(valueOperations.get("emp:id:1")).thenReturn(empJson);

        Emp result = empService.getInfo(1);

        assertNotNull(result);
        assertEquals("test", result.getUsername());
        verify(empMapper, never()).getById(anyInt());
    }

    @Test
    void getInfo_cacheEmptyString_returnsNull() {
        when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("emp:id:99")).thenReturn("");

        Emp result = empService.getInfo(99);

        assertNull(result);
        verify(empMapper, never()).getById(anyInt());
    }
}
