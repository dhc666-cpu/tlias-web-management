package com.dhc.controller;

import com.dhc.pojo.Emp;
import com.dhc.service.EmpService;
import com.dhc.service.RedisService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.IntConsumer;

@Slf4j
@RequestMapping("/performance")
@RestController
public class PerformanceTestController {

    @Autowired
    private EmpService empService;

    @Autowired
    private RedisService redisService;

    @GetMapping("/no-redis")
    public String testWithoutRedis(@RequestParam(defaultValue = "100") int threadCount) throws InterruptedException {
        long totalTime = runConcurrentTest(threadCount, empId -> {
            Emp emp = empService.getInfo(empId);
            log.info("查询员工ID：{}，姓名：{}", empId, emp.getName());
        });
        return "不使用Redis，线程数：" + threadCount + "，总耗时：" + totalTime + "ms，平均耗时：" + (totalTime / (double) threadCount) + "ms";
    }

    @GetMapping("/with-redis")
    public String testWithRedis(@RequestParam(defaultValue = "100") int threadCount) throws InterruptedException {
        for (int i = 1; i <= 10; i++) {
            Emp emp = empService.getInfo(i);
            redisService.set("emp:id:" + i, emp, 3600);
        }

        long totalTime = runConcurrentTest(threadCount, empId -> {
            String key = "emp:id:" + empId;
            Emp emp = (Emp) redisService.get(key);
            if (emp == null) {
                emp = empService.getInfo(empId);
                redisService.set(key, emp, 3600);
            }
            log.info("查询员工ID：{}，姓名：{}", empId, emp.getName());
        });
        return "使用Redis，线程数：" + threadCount + "，总耗时：" + totalTime + "ms，平均耗时：" + (totalTime / (double) threadCount) + "ms";
    }

    @GetMapping("/mixed")
    public String testMixed(@RequestParam(defaultValue = "100") int threadCount) throws InterruptedException {
        for (int i = 1; i <= 5; i++) {
            Emp emp = empService.getInfo(i);
            redisService.set("emp:id:" + i, emp, 3600);
        }

        long totalTime = runConcurrentTest(threadCount, empId -> {
            String key = "emp:id:" + empId;
            Emp emp = (Emp) redisService.get(key);
            if (emp == null) {
                emp = empService.getInfo(empId);
                redisService.set(key, emp, 3600);
            }
            log.info("查询员工ID：{}，姓名：{}", empId, emp.getName());
        });
        return "混合场景（部分缓存），线程数：" + threadCount + "，总耗时：" + totalTime + "ms，平均耗时：" + (totalTime / (double) threadCount) + "ms";
    }

    private long runConcurrentTest(int threadCount, IntConsumer task) throws InterruptedException {
        long startTime = System.currentTimeMillis();
        ExecutorService executorService = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);

        for (int i = 0; i < threadCount; i++) {
            final int empId = i % 10 + 1;
            executorService.submit(() -> {
                try {
                    task.accept(empId);
                } catch (Exception e) {
                    log.error("查询员工失败", e);
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();
        executorService.shutdown();
        return System.currentTimeMillis() - startTime;
    }
}
