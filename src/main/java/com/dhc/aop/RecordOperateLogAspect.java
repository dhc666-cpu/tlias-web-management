package com.dhc.aop;

import com.alibaba.fastjson.JSON;
import com.dhc.anno.Log;
import com.dhc.config.RabbitMQConfig;
import com.dhc.mapper.OperateLogMapper;
import com.dhc.pojo.OperateLog;
import com.dhc.pojo.OperateLogMessage;
import com.dhc.utils.CurrentHolder;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;
import java.util.Arrays;

@Slf4j
@Aspect
@Component
public class RecordOperateLogAspect {

    @Autowired
    private OperateLogMapper operateLogMapper;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    /**
     * 环绕通知，拦截所有标注了@Log 注解的方法
     */
    @Around("@annotation(com.dhc.anno.Log)")
    public Object recordLog(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();

        Object result = joinPoint.proceed();

        long endTime = System.currentTimeMillis();
        long costTime = endTime - startTime;

        Integer operateEmpId = getOperatorId();

        OperateLogMessage logMessage = new OperateLogMessage();
        logMessage.setOperateEmpId(operateEmpId);
        logMessage.setOperateTime(LocalDateTime.now());
        logMessage.setClassName(joinPoint.getTarget().getClass().getName());
        logMessage.setMethodName(joinPoint.getSignature().getName());
        logMessage.setMethodParams(JSON.toJSONString(Arrays.asList(joinPoint.getArgs())));
        logMessage.setReturnValue(JSON.toJSONString(result));
        logMessage.setCostTime(costTime);

        try {
            rabbitTemplate.convertAndSend(
                RabbitMQConfig.LOG_EXCHANGE,
                RabbitMQConfig.LOG_ROUTING_KEY,
                logMessage
            );
            log.debug("操作日志消息已发送到 RabbitMQ");
        } catch (Exception e) {
            log.error("发送操作日志消息失败，操作者：{}，方法：{}.{}，该操作日志将丢失",
                    operateEmpId, logMessage.getClassName(), logMessage.getMethodName(), e);
        }

        return result;
    }

    private Integer getOperatorId() {
        return CurrentHolder.getCurrentId();
    }
}
