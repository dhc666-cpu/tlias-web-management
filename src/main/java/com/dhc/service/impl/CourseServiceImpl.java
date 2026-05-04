package com.dhc.service.impl;

import com.dhc.mapper.CourseMapper;
import com.dhc.pojo.Course;
import com.dhc.pojo.CourseQueryParam;
import com.dhc.pojo.PageResult;
import com.dhc.service.CourseService;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class CourseServiceImpl implements CourseService {

    @Autowired
    private CourseMapper courseMapper;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Override
    public PageResult<Course> page(CourseQueryParam courseQueryParam) {
        PageHelper.startPage(courseQueryParam.getPage(), courseQueryParam.getPageSize());
        List<Course> list = courseMapper.page(courseQueryParam);
        Page<Course> p = (Page<Course>) list;
        return new PageResult<Course>(p.getTotal(), p.getResult());
    }

    @Override
    public Course getById(Integer id) {
        return courseMapper.getById(id);
    }

    @Transactional
    @Override
    public void save(Course course) {
        course.setEnrolledCount(0);
        course.setStatus(course.getStatus() == null ? 1 : course.getStatus());
        course.setCreateTime(LocalDateTime.now());
        course.setUpdateTime(LocalDateTime.now());
        courseMapper.insert(course);
        
        // 同步到Redis：初始化课程已选人数为0
        String enrolledKey = "course:enrolled:" + course.getId();
        redisTemplate.opsForValue().set(enrolledKey, "0");
        log.info("课程{}已同步到Redis，初始容量: {}", course.getId(), course.getCapacity());
    }

    @Transactional
    @Override
    public void update(Course course) {
        course.setUpdateTime(LocalDateTime.now());
        courseMapper.update(course);
        
        /*// 同步到Redis：更新课程容量信息
        String enrolledKey = "course:enrolled:" + course.getId();
        if (course.getCapacity() != null) {
            redisTemplate.expire(enrolledKey, 7, TimeUnit.DAYS);
            log.info("课程{}容量信息已更新到Redis", course.getId());
        }*/
    }

    @Transactional
    @Override
    public void delete(List<Integer> ids) {
        courseMapper.deleteByIds(ids);
        
        /*// 从Redis中删除相关数据
        for (Integer id : ids) {
            String enrolledKey = "course:enrolled:" + id;
            redisTemplate.delete(enrolledKey);
            log.info("课程{}已从Redis中删除", id);
        }*/
    }

    @Override
    public List<Course> getAvailableElectives() {
        return courseMapper.getAvailableElectives();
    }
}