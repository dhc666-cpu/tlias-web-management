package com.dhc.consumer;



import com.dhc.config.RabbitMQConfig;
import com.dhc.pojo.AttendanceStatistics;
import com.dhc.pojo.NotificationMessage;
import com.dhc.service.AttendanceService;
import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Slf4j
@Component
public class AttendanceConsumer {

    @Autowired
    private AttendanceService attendanceService;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @RabbitListener(queues = RabbitMQConfig.ATTENDANCE_STATS_QUEUE)
    public void handleAttendanceUpdate(Integer empId, Channel channel, Message amqpMessage) {
        try {
            log.info("收到考勤更新消息，员工ID：{}", empId);
            
            LocalDateTime now = LocalDateTime.now();
            AttendanceStatistics statistics = attendanceService.getStatistics(
                empId, 
                now.getYear(), 
                now.getMonthValue()
            );
            
            log.info("员工{}考勤统计更新完成：出勤率{}%", empId, statistics.getAttendanceRate());
            
            if (statistics.getAttendanceRate() < 80.0) {
                sendWarningNotification(empId, statistics);
            }
            
            channel.basicAck(amqpMessage.getMessageProperties().getDeliveryTag(), false);
            log.info("考勤更新消息处理完成");
            
        } catch (Exception e) {
            log.error("处理考勤更新消息失败", e);
            try {
                channel.basicNack(amqpMessage.getMessageProperties().getDeliveryTag(), false, true);
            } catch (Exception ex) {
                log.error("消息拒绝失败", ex);
            }
        }
    }

    private void sendWarningNotification(Integer empId, AttendanceStatistics statistics) {
        try {
            NotificationMessage notification = new NotificationMessage();
            notification.setReceiverId(empId);
            notification.setReceiverType("EMPLOYEE");
            notification.setTitle("考勤警告");
            notification.setContent(String.format(
                "您本月的出勤率为%.2f%%，低于80%，请注意按时打卡！",
                statistics.getAttendanceRate()
            ));
            notification.setType("ATTENDANCE");
            notification.setSendTime(LocalDateTime.now());
            
            rabbitTemplate.convertAndSend(
                RabbitMQConfig.NOTIFICATION_EXCHANGE,
                RabbitMQConfig.TEACHER_NOTIFY_ROUTING_KEY,
                notification
            );
            
            log.info("考勤警告通知已发送给员工{}", empId);
        } catch (Exception e) {
            log.error("发送考勤警告通知失败", e);
        }
    }
}
