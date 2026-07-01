package com.dhc.controller;

import com.dhc.anno.RequireRole;
import com.dhc.pojo.Emp;
import com.dhc.service.EmpService;
import com.dhc.service.RedisService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

@Slf4j
@RequestMapping("/performance")
@RestController
@RequireRole({1})
public class PerformanceTestController {

    @Autowired
    private EmpService empService;

    @Autowired
    private RedisService redisService;

    // 测试不使用Redis的并发查询
    @GetMapping("/no-redis")
    public String testWithoutRedis(@RequestParam(defaultValue = "100") int threadCount) throws InterruptedException {
        if (threadCount > 200) {
            threadCount = 200;
        }
        long startTime = System.currentTimeMillis();
        ExecutorService executorService = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);

        for (int i = 0; i < threadCount; i++) {
            final int empId = i % 10 + 1; // 模拟查询1-10的员工
            executorService.submit(() -> {
                try {
                    // 直接从数据库查询
                    Emp emp = empService.getInfo(empId);
                    log.info("查询员工ID：{}，姓名：{}", empId, emp.getName());
                } catch (Exception e) {
                    log.error("查询员工失败", e);
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();
        executorService.shutdown();
        long endTime = System.currentTimeMillis();
        long totalTime = endTime - startTime;

        return "不使用Redis，线程数：" + threadCount + "，总耗时：" + totalTime + "ms，平均耗时：" + (totalTime / (double) threadCount) + "ms";
    }

    // 测试使用Redis的并发查询
    @GetMapping("/with-redis")
    public String testWithRedis(@RequestParam(defaultValue = "100") int threadCount) throws InterruptedException {
        if (threadCount > 200) {
            threadCount = 200;
        }
        // 预热缓存
        for (int i = 1; i <= 10; i++) {
            Emp emp = empService.getInfo(i);
            String key = "emp:id:" + i;
            redisService.set(key, emp, 3600);
        }

        long startTime = System.currentTimeMillis();
        ExecutorService executorService = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);

        for (int i = 0; i < threadCount; i++) {
            final int empId = i % 10 + 1; // 模拟查询1-10的员工
            executorService.submit(() -> {
                try {
                    // 从Redis缓存获取
                    String key = "emp:id:" + empId;
                    Emp emp = (Emp) redisService.get(key);
                    if (emp == null) {
                        // 缓存未命中，从数据库查询
                        emp = empService.getInfo(empId);
                        redisService.set(key, emp, 3600);
                    }
                    log.info("查询员工ID：{}，姓名：{}", empId, emp.getName());
                } catch (Exception e) {
                    log.error("查询员工失败", e);
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();
        executorService.shutdown();
        long endTime = System.currentTimeMillis();
        long totalTime = endTime - startTime;

        return "使用Redis，线程数：" + threadCount + "，总耗时：" + totalTime + "ms，平均耗时：" + (totalTime / (double) threadCount) + "ms";
    }

    // 测试混合场景（部分缓存命中）
    @GetMapping("/mixed")
    public String testMixed(@RequestParam(defaultValue = "100") int threadCount) throws InterruptedException {
        if (threadCount > 200) {
            threadCount = 200;
        }
        // 只缓存部分数据
        for (int i = 1; i <= 5; i++) {
            Emp emp = empService.getInfo(i);
            String key = "emp:id:" + i;
            redisService.set(key, emp, 3600);
        }

        long startTime = System.currentTimeMillis();
        ExecutorService executorService = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);

        for (int i = 0; i < threadCount; i++) {
            final int empId = i % 10 + 1; // 模拟查询1-10的员工
            executorService.submit(() -> {
                try {
                    // 尝试从Redis缓存获取
                    String key = "emp:id:" + empId;
                    Emp emp = (Emp) redisService.get(key);
                    if (emp == null) {
                        // 缓存未命中，从数据库查询
                        emp = empService.getInfo(empId);
                        redisService.set(key, emp, 3600);
                    }
                    log.info("查询员工ID：{}，姓名：{}", empId, emp.getName());
                } catch (Exception e) {
                    log.error("查询员工失败", e);
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();
        executorService.shutdown();
        long endTime = System.currentTimeMillis();
        long totalTime = endTime - startTime;

        return "混合场景（部分缓存），线程数：" + threadCount + "，总耗时：" + totalTime + "ms，平均耗时：" + (totalTime / (double) threadCount) + "ms";
    }
}