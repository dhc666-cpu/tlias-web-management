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

@Slf4j
@Component
public class OperateLogConsumer {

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
                channel.basicNack(amqpMessage.getMessageProperties().getDeliveryTag(), false, false);
            } catch (Exception ex) {
                log.error("消息拒绝失败", ex);
            }
        }
    }
}
