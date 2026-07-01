package com.dhc.service.impl;

import com.dhc.config.RabbitMQConfig;
import com.dhc.mapper.CourseMapper;
import com.dhc.mapper.EnrollmentMapper;
import com.dhc.pojo.*;
import com.dhc.service.EnrollmentService;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Slf4j
@Service
public class EnrollmentServiceImpl implements EnrollmentService {

    @Autowired
    private EnrollmentMapper enrollmentMapper;

    @Autowired
    private CourseMapper courseMapper;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private RedissonClient redissonClient;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    private static final DefaultRedisScript<Long> ENROLL_SCRIPT;
    
    static {
        ENROLL_SCRIPT = new DefaultRedisScript<>();
        ENROLL_SCRIPT.setLocation(new ClassPathResource("enroll_check.lua"));
        ENROLL_SCRIPT.setResultType(Long.class);
    }

    
    @Override
    public PageResult<Enrollment> page(EnrollmentQueryParam enrollmentQueryParam) {
        PageHelper.startPage(enrollmentQueryParam.getPage(), enrollmentQueryParam.getPageSize());
        List<Enrollment> list = enrollmentMapper.page(enrollmentQueryParam);
        Page<Enrollment> p = (Page<Enrollment>) list;
        return new PageResult<Enrollment>(p.getTotal(), p.getResult());
    }

    /*
    * 学生选课（核心业务逻辑）
    * */
    @Override
    public void enroll(Integer studentId, Integer courseId) {
        log.info("学生{}尝试选择课程{}", studentId, courseId);

        Course course = courseMapper.getById(courseId);
        if (course == null) {
            throw new RuntimeException("课程不存在");
        }

        if (course.getStatus() == 0) {
            throw new RuntimeException("课程已禁用，无法选课");
        }

        LocalDateTime now = LocalDateTime.now();
        if (course.getStartTime() == null || course.getEndTime() == null) {
            throw new RuntimeException("课程选课时间未设置");
        }
        if (now.isBefore(course.getStartTime())) {
            throw new RuntimeException("选课尚未开始，开始时间：" + course.getStartTime());
        }
        if (now.isAfter(course.getEndTime())) {
            throw new RuntimeException("选课已结束，结束时间：" + course.getEndTime());
        }

        // 准备 Redis key
        String enrolledKey = "course:enrolled:" + courseId;
        String studentCoursesKey = "student:courses:" + studentId;

        // 执行lua脚本
        Long result = stringRedisTemplate.execute(
                ENROLL_SCRIPT,
                Arrays.asList(enrolledKey, studentCoursesKey),
                course.getCapacity().toString(),
                courseId.toString()
        );

        // 处理返回结果
        if (result == null) {
            throw new RuntimeException("系统异常，请稍后重试");
        }

        switch (result.intValue()) {
            case 1:
                // 选课成功，发送消息到 RabbitMQ 异步处理
                EnrollRequest request = new EnrollRequest(studentId, courseId);
                rabbitTemplate.convertAndSend(
                    RabbitMQConfig.ENROLLMENT_EXCHANGE,
                    RabbitMQConfig.ENROLL_PROCESS_ROUTING_KEY,
                    request
                );
                log.info("学生{}选课请求已发送到 RabbitMQ", studentId);
                break;
            case 0:
                throw new RuntimeException("课程已满，无法选课");
            case -1:
                throw new RuntimeException("你已经选过这门课程了");
            default:
                throw new RuntimeException("系统异常，请稍后重试");
        }
    }

    /**
     * 回滚 Redis 状态（使用 Lua 脚本保证原子性）
     */
    private void rollbackRedis(String enrolledKey, String studentCoursesKey, Integer courseId) {
        try {
            String rollbackScript = 
                "redis.call('DECR', KEYS[1]); " +
                "redis.call('SREM', KEYS[2], ARGV[1]);";
            stringRedisTemplate.execute(
                new DefaultRedisScript<>(rollbackScript, Void.class),
                Arrays.asList(enrolledKey, studentCoursesKey),
                courseId.toString()
            );
            log.warn("Redis状态已回滚，课程:{}, 学生:{}", courseId, enrolledKey);
        } catch (Exception e) {
            log.error("Redis回滚失败，课程:{}，enrolledKey:{}，studentCoursesKey:{}，数据可能不一致", 
                    courseId, enrolledKey, studentCoursesKey, e);
        }
    }

    /**
     * 异步处理选课，写入数据库并发送消息（由消费者调用）
     */
    @Transactional
    public void processEnrollInDB(Integer studentId, Integer courseId) {
        try {
            Enrollment existEnrollment = enrollmentMapper.getByStudentAndCourse(studentId, courseId);
            
            if (existEnrollment != null && existEnrollment.getStatus() == 1) {
                log.warn("学生{}已经选过课程{}，跳过数据库操作", studentId, courseId);
                sendEnrollFailMessage(studentId, courseId, "你已经选过这门课程了");
                return;
            }

            if (existEnrollment != null && existEnrollment.getStatus() == 0) {
                existEnrollment.setEnrollTime(LocalDateTime.now());
                existEnrollment.setStatus(1);
                existEnrollment.setUpdateTime(LocalDateTime.now());
                enrollmentMapper.reEnroll(existEnrollment);
                log.info("学生{}重新选择课程{}（数据库）", studentId, courseId);
            } else {
                Enrollment enrollment = new Enrollment();
                enrollment.setStudentId(studentId);
                enrollment.setCourseId(courseId);
                enrollment.setEnrollTime(LocalDateTime.now());
                enrollment.setStatus(1);
                enrollment.setCreateTime(LocalDateTime.now());
                enrollment.setUpdateTime(LocalDateTime.now());
                enrollmentMapper.insert(enrollment);
                log.info("学生{}首次选择课程{}（数据库）", studentId, courseId);
            }

            int affectedRows = courseMapper.incrementEnrolledCount(courseId);
            if (affectedRows == 0) {
                throw new RuntimeException("数据库更新失败，课程可能已满或数据不一致");
            }
            log.info("学生{}选课成功（数据库），影响行数:{}", studentId, courseId, affectedRows);
            
            sendEnrollSuccessMessage(studentId, courseId);
            
        } catch (Exception e) {
            log.error("数据库选课失败，学生:{}, 课程:{}", studentId, courseId, e);
            
            sendEnrollFailMessage(studentId, courseId, e.getMessage());
            
            throw e;
        }
    }

    private void sendEnrollSuccessMessage(Integer studentId, Integer courseId) {
        try {
            Course course = courseMapper.getById(courseId);
            EnrollmentMessage message = new EnrollmentMessage();
            message.setStudentId(studentId);
            message.setCourseId(courseId);
            message.setCourseName(course != null ? course.getName() : "未知课程");
            message.setEnrollTime(LocalDateTime.now());
            message.setStatus("SUCCESS");
            message.setMessage("选课成功");
            
            rabbitTemplate.convertAndSend(
                RabbitMQConfig.ENROLLMENT_EXCHANGE,
                RabbitMQConfig.ENROLL_SUCCESS_ROUTING_KEY,
                message
            );
            
            log.info("选课成功消息已发送到 RabbitMQ，学生:{}, 课程:{}", studentId, courseId);
        } catch (Exception e) {
            log.error("发送选课成功消息失败，学生:{}，课程:{}，通知将丢失", studentId, courseId, e);
        }
    }

    private void sendEnrollFailMessage(Integer studentId, Integer courseId, String errorMsg) {
        try {
            Course course = courseMapper.getById(courseId);
            EnrollmentMessage message = new EnrollmentMessage();
            message.setStudentId(studentId);
            message.setCourseId(courseId);
            message.setCourseName(course != null ? course.getName() : "未知课程");
            message.setEnrollTime(LocalDateTime.now());
            message.setStatus("FAIL");
            message.setMessage(errorMsg);
            
            rabbitTemplate.convertAndSend(
                RabbitMQConfig.ENROLLMENT_EXCHANGE,
                RabbitMQConfig.ENROLL_FAIL_ROUTING_KEY,
                message
            );
            
            log.info("选课失败消息已发送到 RabbitMQ，学生:{}, 课程:{}", studentId, courseId);
        } catch (Exception e) {
            log.error("发送选课失败消息失败，学生:{}，课程:{}，通知将丢失", studentId, courseId, e);
        }
    }


//    public void enroll(Integer studentId, Integer courseId) {
//        String lockKey = "enroll_lock:course:" + courseId;
//        RLock lock = redissonClient.getLock(lockKey);
//
//        boolean isLocked = false;
//
//        try {
//            isLocked = lock.tryLock(10,30, TimeUnit.SECONDS);
//
//            if(!isLocked){
//                throw new RuntimeException("系统繁忙，请稍后再试");
//            }
//
//            log.info("学生{}尝试选择课程{}", studentId, courseId);
//
//            Course course = courseMapper.getById(courseId);
//            if (course == null) {
//                throw new RuntimeException("课程不存在");
//            }
//
//            if (course.getStatus() == 0) {
//                throw new RuntimeException("课程已禁用，无法选课");
//            }
//
//            if (course.getEnrolledCount() >= course.getCapacity()) {
//                throw new RuntimeException("课程已满，无法选课");
//            }
//
//
//            LocalDateTime now = LocalDateTime.now();
//            if (course.getStartTime() == null || course.getEndTime() == null) {
//                throw new RuntimeException("课程选课时间未设置");
//            }
//            if (now.isBefore(course.getStartTime())) {
//                throw new RuntimeException("选课尚未开始，开始时间：" + course.getStartTime());
//            }
//            if (now.isAfter(course.getEndTime())) {
//                throw new RuntimeException("选课已结束，结束时间：" + course.getEndTime());
//            }
//
//
//            Enrollment existEnrollment = enrollmentMapper.getByStudentAndCourse(studentId, courseId);
//            if (existEnrollment != null && existEnrollment.getStatus() == 1) {
//                throw new RuntimeException("你已经选过这门课程了");
//            }
//
//            if (existEnrollment != null && existEnrollment.getStatus() == 0) {
//                existEnrollment.setEnrollTime(LocalDateTime.now());
//                existEnrollment.setStatus(1);
//                existEnrollment.setUpdateTime(LocalDateTime.now());
//                enrollmentMapper.reEnroll(existEnrollment);
//                log.info("学生{}重新选择课程{}", studentId, courseId);
//            } else {
//                Enrollment enrollment = new Enrollment();
//                enrollment.setStudentId(studentId);
//                enrollment.setCourseId(courseId);
//                enrollment.setEnrollTime(LocalDateTime.now());
//                enrollment.setStatus(1);
//                enrollment.setCreateTime(LocalDateTime.now());
//                enrollment.setUpdateTime(LocalDateTime.now());
//                enrollmentMapper.insert(enrollment);
//                log.info("学生{}首次选择课程{}", studentId, courseId);
//            }
//
//            courseMapper.incrementEnrolledCount(courseId);
//
//            log.info("学生{}成功选择课程{}", studentId, courseId);
//        } catch (InterruptedException e) {
//            Thread.currentThread().interrupt();
//            log.error("获取分布式锁被中断", e);
//            throw new RuntimeException("系统繁忙，请稍后重试");
//        } finally {
//            if (isLocked && lock.isHeldByCurrentThread()) {
//                lock.unlock();
//                log.debug("释放分布式锁: {}", lockKey);
//            }
//        }
//    }

    /*
    * 学生退选
    * */
    @Transactional
    @Override
    public void withdraw(Integer enrollmentId) {
        log.info("退选选课记录{}", enrollmentId);

        Enrollment enrollment = enrollmentMapper.getById(enrollmentId);
        if (enrollment == null) {
            throw new RuntimeException("选课记录不存在");
        }

        if (enrollment.getStatus() == 0) {
            throw new RuntimeException("已经退选过了");
        }

        enrollment.setUpdateTime(LocalDateTime.now());
        enrollmentMapper.withdraw(enrollment);

        int affectedRows = courseMapper.decrementEnrolledCount(enrollment.getCourseId());
        if (affectedRows == 0) {
            log.warn("退选时数据库更新受影响行数为0，课程ID:{}", enrollment.getCourseId());
        }

        // 同步清理 Redis（只在数据库操作成功后执行）
        String enrolledKey = "course:enrolled:" + enrollment.getCourseId();
        String studentCoursesKey = "student:courses:" + enrollment.getStudentId();
        
        // 先检查 Redis 中是否存在该学生的选课记录，避免重复扣减
        Boolean isMember = stringRedisTemplate.opsForSet().isMember(studentCoursesKey, String.valueOf(enrollment.getCourseId()));
        if (Boolean.TRUE.equals(isMember)) {
            stringRedisTemplate.opsForValue().decrement(enrolledKey);
            stringRedisTemplate.opsForSet().remove(studentCoursesKey, String.valueOf(enrollment.getCourseId()));
            log.info("Redis状态已同步清理");
        } else {
            log.warn("Redis中未找到学生{}的课程{}记录，可能异步线程还未处理", enrollment.getStudentId(), enrollment.getCourseId());
        }

        log.info("成功退选选课记录{}", enrollmentId);
    }

    @Override
    public List<Enrollment> getMyCourses(Integer studentId) {
        return enrollmentMapper.getByStudentId(studentId);
    }


    @Transactional
    @Override
    public void delete(List<Integer> ids) {
        enrollmentMapper.deleteByIds(ids);
    }

//    @Override
//    public Result seckill(Integer courseId) {
//
//
//        //1.查询课程
//
//        //2.判断秒杀课是否开启
//
//        //3.判断秒杀课是否结束
//
//        //4.判断课容量是否充足
//
//        //5.增加选课人数
//
//        //6.创建选课记录
//
//        //7.返回结果
//        return null;
//    }
}