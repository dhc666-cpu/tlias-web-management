package com.dhc.consumer;



import com.dhc.config.RabbitMQConfig;
import com.dhc.mapper.OperateLogMapper;
import com.dhc.pojo.OperateLog;
import com.dhc.pojo.OperateLogMessage;
import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class OperateLogConsumer {

    private static final int MAX_RETRY_COUNT = 3;

    @Autowired
    private OperateLogMapper operateLogMapper;

    @RabbitListener(queues = RabbitMQConfig.OPERATE_LOG_QUEUE)
    public void handleOperateLog(OperateLogMessage message, Channel channel, Message amqpMessage) {
        try {
            log.debug("收到操作日志消息：{}", message);
            
            OperateLog operateLog = new OperateLog();
            operateLog.setOperateEmpId(message.getOperateEmpId());
            operateLog.setOperateTime(message.getOperateTime());
            operateLog.setClassName(message.getClassName());
            operateLog.setMethodName(message.getMethodName());
            operateLog.setMethodParams(message.getMethodParams());
            operateLog.setReturnValue(message.getReturnValue());
            operateLog.setCostTime(message.getCostTime());
            
            operateLogMapper.insert(operateLog);
            
            channel.basicAck(amqpMessage.getMessageProperties().getDeliveryTag(), false);
            log.debug("操作日志已保存到数据库");
            
        } catch (Exception e) {
            log.error("保存操作日志失败", e);
            try {
                boolean requeue = shouldRequeue(amqpMessage);
                channel.basicNack(amqpMessage.getMessageProperties().getDeliveryTag(), false, requeue);
                if (!requeue) {
                    log.error("操作日志消息已达到最大重试次数，消息已丢弃：{}", message);
                }
            } catch (Exception ex) {
                log.error("消息拒绝失败", ex);
            }
        }
    }

    private boolean shouldRequeue(Message amqpMessage) {
        Map<String, Object> headers = amqpMessage.getMessageProperties().getHeaders();
        List<Map<String, ?>> xDeath = (List<Map<String, ?>>) headers.get("x-death");
        if (xDeath != null && !xDeath.isEmpty()) {
            Long count = (Long) xDeath.get(0).get("count");
            if (count != null && count >= MAX_RETRY_COUNT) {
                return false;
            }
        }
        Boolean redelivered = amqpMessage.getMessageProperties().getRedelivered();
        if (Boolean.TRUE.equals(redelivered)) {
            Long retryCount = (Long) headers.get("x-retry-count");
            return retryCount == null || retryCount < MAX_RETRY_COUNT;
        }
        return true;
    }
}
