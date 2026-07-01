package com.dhc.service.impl;

import com.dhc.mapper.ClazzMapper;
import com.dhc.pojo.Clazz;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClazzServiceImplTest {

    @Mock
    private ClazzMapper clazzMapper;

    @InjectMocks
    private ClazzServiceImpl clazzService;

    @Test
    void getById_endedClass_setsStatusFinished() {
        Clazz clazz = new Clazz();
        clazz.setId(1);
        clazz.setBeginDate(LocalDate.now().minusMonths(6));
        clazz.setEndDate(LocalDate.now().minusDays(1));
        when(clazzMapper.getById(1)).thenReturn(clazz);

        Clazz result = clazzService.getById(1);

        assertEquals("已结课", result.getStatus());
    }

    @Test
    void getById_futureClass_setsStatusNotStarted() {
        Clazz clazz = new Clazz();
        clazz.setId(2);
        clazz.setBeginDate(LocalDate.now().plusDays(1));
        clazz.setEndDate(LocalDate.now().plusMonths(6));
        when(clazzMapper.getById(2)).thenReturn(clazz);

        Clazz result = clazzService.getById(2);

        assertEquals("未开班", result.getStatus());
    }

    @Test
    void getById_ongoingClass_setsStatusInProgress() {
        Clazz clazz = new Clazz();
        clazz.setId(3);
        clazz.setBeginDate(LocalDate.now().minusDays(1));
        clazz.setEndDate(LocalDate.now().plusDays(1));
        when(clazzMapper.getById(3)).thenReturn(clazz);

        Clazz result = clazzService.getById(3);

        assertEquals("在读中", result.getStatus());
    }

    @Test
    void getById_notFound_returnsNull() {
        when(clazzMapper.getById(999)).thenReturn(null);

        Clazz result = clazzService.getById(999);

        assertNull(result);
    }

    @Test
    void save_setsTimestampsAndCallsMapper() {
        Clazz clazz = new Clazz();
        clazz.setName("Java Class");

        clazzService.save(clazz);

        assertNotNull(clazz.getCreateTime());
        assertNotNull(clazz.getUpdateTime());
        verify(clazzMapper).insert(clazz);
    }

    @Test
    void update_setsUpdateTimeAndCallsMapper() {
        Clazz clazz = new Clazz();
        clazz.setId(1);
        clazz.setName("Updated Class");

        clazzService.update(clazz);

        assertNotNull(clazz.getUpdateTime());
        verify(clazzMapper).update(clazz);
    }

    @Test
    void delete_callsMapperWithIds() {
        List<Integer> ids = Arrays.asList(1, 2);

        clazzService.delete(ids);

        verify(clazzMapper).deleteByIds(ids);
    }
}
