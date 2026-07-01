package com.dhc.service.impl;

import com.dhc.mapper.StudentMapper;
import com.dhc.pojo.PageResult;
import com.dhc.pojo.Student;
import com.dhc.pojo.StudentQueryParam;
import com.dhc.service.StudentService;
import com.dhc.utils.PageUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class StudentServiceImpl implements StudentService {

    @Autowired
    private StudentMapper studentMapper;

    /*
    * 条件分页查询学生列表
    * */
    @Override
    public PageResult<Student> page(StudentQueryParam studentQueryParam) {
        return PageUtils.paginate(studentQueryParam, () -> studentMapper.page(studentQueryParam));
    }

    /*
    * 根据ID查询学生详情
    * */
    @Override
    public Student getById(Integer id) {
        return studentMapper.getById(id);
    }

    /*
    * 新增学生
    * */
    @Transactional
    @Override
    public void save(Student student) {
        student.setCreateTime(LocalDateTime.now());
        student.setUpdateTime(LocalDateTime.now());
        studentMapper.insert(student);
    }

    /*
    * 修改学生
    * */
    @Transactional
    @Override
    public void update(Student student) {
        student.setUpdateTime(LocalDateTime.now());
        studentMapper.update(student);
    }

    /*
    * 删除学生
    * */
    @Transactional
    @Override
    public void delete(List<Integer> ids) {
        studentMapper.deleteByIds(ids);
    }

    /*
    * 学生登录
    * */
    @Override
    public Student login(Student student) {
        return studentMapper.selectByNoAndPassword(student);
    }
}