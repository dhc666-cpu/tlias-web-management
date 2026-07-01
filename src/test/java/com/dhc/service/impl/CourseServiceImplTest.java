package com.dhc.service.impl;

import com.dhc.mapper.CourseMapper;
import com.dhc.pojo.Course;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CourseServiceImplTest {

    @Mock
    private CourseMapper courseMapper;

    @Mock
    private StringRedisTemplate redisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    @InjectMocks
    private CourseServiceImpl courseService;

    @Test
    void getById_returnsCourse() {
        Course course = new Course();
        course.setId(1);
        course.setName("Java Basics");
        when(courseMapper.getById(1)).thenReturn(course);

        Course result = courseService.getById(1);

        assertNotNull(result);
        assertEquals("Java Basics", result.getName());
    }

    @Test
    void getById_notFound_returnsNull() {
        when(courseMapper.getById(999)).thenReturn(null);

        Course result = courseService.getById(999);

        assertNull(result);
    }

    @Test
    void save_setsDefaultsAndCallsMapper() {
        Course course = new Course();
        course.setName("Spring Boot");
        course.setCapacity(30);
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);

        courseService.save(course);

        assertEquals(0, course.getEnrolledCount());
        assertEquals(1, course.getStatus());
        assertNotNull(course.getCreateTime());
        assertNotNull(course.getUpdateTime());
        verify(courseMapper).insert(course);
    }

    @Test
    void save_preservesExplicitStatus() {
        Course course = new Course();
        course.setName("Optional Course");
        course.setStatus(0);
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);

        courseService.save(course);

        assertEquals(0, course.getStatus());
    }

    @Test
    void update_setsUpdateTimeAndCallsMapper() {
        Course course = new Course();
        course.setId(1);
        course.setName("Updated Course");

        courseService.update(course);

        assertNotNull(course.getUpdateTime());
        verify(courseMapper).update(course);
    }

    @Test
    void delete_callsMapperWithIds() {
        List<Integer> ids = Arrays.asList(1, 2);

        courseService.delete(ids);

        verify(courseMapper).deleteByIds(ids);
    }

    @Test
    void getAvailableElectives_callsMapper() {
        Course c1 = new Course();
        c1.setId(1);
        c1.setType(2);
        when(courseMapper.getAvailableElectives()).thenReturn(Arrays.asList(c1));

        List<Course> result = courseService.getAvailableElectives();

        assertEquals(1, result.size());
        verify(courseMapper).getAvailableElectives();
    }
}
