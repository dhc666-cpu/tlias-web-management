package com.dhc.task;


import com.dhc.mapper.CourseMapper;
import com.dhc.mapper.EnrollmentMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Set;

@Slf4j
@Component
public class EnrollmentReconcileTask {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private CourseMapper courseMapper;

    @Autowired
    private EnrollmentMapper enrollmentMapper;

    /**
     * 每分钟执行一次数据对账
     */
    @Scheduled(cron = "0 * * * * ?")
    public void reconcile() {
        log.info("开始执行选课数据对账任务");
        
        try {
            // 1. 获取所有课程的 Redis key
            Set<String> enrolledKeys = stringRedisTemplate.keys("course:enrolled:*");
            if (enrolledKeys == null || enrolledKeys.isEmpty()) {
                log.info("没有需要同步的课程数据");
                return;
            }

            int successCount = 0;
            int failCount = 0;

            for (String key : enrolledKeys) {
                try {
                    // 提取 courseId: course:enrolled:1 -> 1
                    String courseIdStr = key.replace("course:enrolled:", "");
                    Integer courseId = Integer.parseInt(courseIdStr);

                    // 2. 获取 Redis 中的已选人数
                    String redisCountStr = stringRedisTemplate.opsForValue().get(key);
                    if (redisCountStr == null) {
                        continue;
                    }
                    int redisCount = Integer.parseInt(redisCountStr);

                    // 3. 获取数据库中的已选人数
                    int dbCount = getDbEnrolledCount(courseId);

                    // 4. 比较并修复
                    if (redisCount != dbCount) {
                        log.warn("发现数据不一致 - 课程:{}, Redis:{}, DB:{}", 
                                courseId, redisCount, dbCount);
                        
                        // 以数据库为准，修正 Redis
                        stringRedisTemplate.opsForValue().set(key, String.valueOf(dbCount));
                        log.info("已修正课程{}的Redis数据: {} -> {}", courseId, redisCount, dbCount);
                        successCount++;
                    }
                } catch (Exception e) {
                    log.error("处理课程数据对账失败, key:{}", key, e);
                    failCount++;
                }
            }

            log.info("选课数据对账完成 - 成功:{}, 失败:{}", successCount, failCount);

        } catch (Exception e) {
            log.error("选课数据对账任务执行失败", e);
        }
    }

    /**
     * 从数据库查询课程已选人数
     */
    private int getDbEnrolledCount(Integer courseId) {
        return enrollmentMapper.countByCourseIdAndStatus(courseId, 1);
    }
}
