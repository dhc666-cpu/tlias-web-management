package com.dhc.consumer;



import com.dhc.config.RabbitMQConfig;
import com.dhc.pojo.EnrollmentMessage;
import com.dhc.pojo.EnrollRequest;
import com.dhc.pojo.NotificationMessage;
import com.dhc.service.EnrollmentService;
import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class EnrollmentConsumer {

    private static final int MAX_RETRY_COUNT = 3;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private EnrollmentService enrollmentService;

    /**
     * 消费选课处理请求，异步写入数据库
     */
    @RabbitListener(queues = RabbitMQConfig.ENROLL_PROCESS_QUEUE)
    public void handleEnrollProcess(EnrollRequest request, Channel channel, Message amqpMessage) {
        try {
            log.info("收到选课处理请求：学生{}，课程{}", request.getStudentId(), request.getCourseId());
            
            // 调用服务层方法写入数据库
            enrollmentService.processEnrollInDB(request.getStudentId(), request.getCourseId());
            
            // 手动确认消息
            channel.basicAck(amqpMessage.getMessageProperties().getDeliveryTag(), false);
            log.info("选课处理完成");
            
        } catch (Exception e) {
            log.error("处理选课请求失败", e);
            try {
                boolean requeue = shouldRequeue(amqpMessage);
                channel.basicNack(amqpMessage.getMessageProperties().getDeliveryTag(), false, requeue);
                if (!requeue) {
                    log.error("选课请求已达到最大重试次数，消息已丢弃：学生{}，课程{}", 
                            request.getStudentId(), request.getCourseId());
                }
            } catch (Exception ex) {
                log.error("消息拒绝失败", ex);
            }
        }
    }

    @RabbitListener(queues = RabbitMQConfig.ENROLL_SUCCESS_QUEUE)
    public void handleEnrollSuccess(EnrollmentMessage message, Channel channel, Message amqpMessage) {
        try {
            log.info("收到选课成功消息：学生{}，课程{}", message.getStudentId(), message.getCourseId());
            
            sendNotification(message, "SUCCESS");
            
            channel.basicAck(amqpMessage.getMessageProperties().getDeliveryTag(), false);
            log.info("选课成功消息处理完成");
            
        } catch (Exception e) {
            log.error("处理选课成功消息失败", e);
            try {
                boolean requeue = shouldRequeue(amqpMessage);
                channel.basicNack(amqpMessage.getMessageProperties().getDeliveryTag(), false, requeue);
                if (!requeue) {
                    log.error("选课成功消息已达到最大重试次数，消息已丢弃：学生{}，课程{}", 
                            message.getStudentId(), message.getCourseId());
                }
            } catch (Exception ex) {
                log.error("消息拒绝失败", ex);
            }
        }
    }

    @RabbitListener(queues = RabbitMQConfig.ENROLL_FAIL_QUEUE)
    public void handleEnrollFail(EnrollmentMessage message, Channel channel, Message amqpMessage) {
        try {
            log.warn("收到选课失败消息：学生{}，课程{}，原因：{}", 
                message.getStudentId(), message.getCourseId(), message.getMessage());
            
            sendNotification(message, "FAIL");
            
            channel.basicAck(amqpMessage.getMessageProperties().getDeliveryTag(), false);
            log.info("选课失败消息处理完成");
            
        } catch (Exception e) {
            log.error("处理选课失败消息失败", e);
            try {
                channel.basicNack(amqpMessage.getMessageProperties().getDeliveryTag(), false, false);
            } catch (Exception ex) {
                log.error("消息拒绝失败", ex);
            }
        }
    }

    private void sendNotification(EnrollmentMessage message, String status) {
        try {
            NotificationMessage notification = new NotificationMessage();
            notification.setReceiverId(message.getStudentId());
            notification.setReceiverType("STUDENT");
            notification.setTitle("选课结果通知");
            notification.setContent(String.format(
                "您选择的课程《%s》%s！%s",
                message.getCourseName(),
                "SUCCESS".equals(status) ? "选课成功" : "选课失败",
                message.getMessage()
            ));
            notification.setType("ENROLLMENT");
            notification.setSendTime(LocalDateTime.now());
            
            rabbitTemplate.convertAndSend(
                RabbitMQConfig.NOTIFICATION_EXCHANGE,
                RabbitMQConfig.STUDENT_NOTIFY_ROUTING_KEY,
                notification
            );
            
            log.info("选课通知已发送给学生{}", message.getStudentId());
        } catch (Exception e) {
            log.error("发送选课通知失败，学生{}，课程{}，状态{}", 
                    message.getStudentId(), message.getCourseId(), status, e);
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
