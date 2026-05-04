package com.dhc.config;



import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    // ==================== 交换机定义 ====================
    
    /**
     * 选课业务交换机
     */
    public static final String ENROLLMENT_EXCHANGE = "enrollment.exchange";
    
    /**
     * 通知业务交换机
     */
    public static final String NOTIFICATION_EXCHANGE = "notification.exchange";
    
    /**
     * 日志业务交换机
     */
    public static final String LOG_EXCHANGE = "log.exchange";
    
    /**
     * 考勤业务交换机
     */
    public static final String ATTENDANCE_EXCHANGE = "attendance.exchange";

    // ==================== 队列定义 ====================
    
    /**
     * 选课成功队列
     */
    public static final String ENROLL_SUCCESS_QUEUE = "enroll.success.queue";
    
    /**
     * 选课失败队列
     */
    public static final String ENROLL_FAIL_QUEUE = "enroll.fail.queue";
    
    /**
     * 选课处理队列（用于异步写入数据库）
     */
    public static final String ENROLL_PROCESS_QUEUE = "enroll.process.queue";
    
    /**
     * 学生通知队列
     */
    public static final String STUDENT_NOTIFICATION_QUEUE = "student.notification.queue";
    
    /**
     * 老师通知队列
     */
    public static final String TEACHER_NOTIFICATION_QUEUE = "teacher.notification.queue";
    
    /**
     * 操作日志队列
     */
    public static final String OPERATE_LOG_QUEUE = "operate.log.queue";
    
    /**
     * 考勤统计队列
     */
    public static final String ATTENDANCE_STATS_QUEUE = "attendance.stats.queue";
    
    /**
     * 死信交换机
     */
    public static final String DLX_EXCHANGE = "dlx.exchange";
    
    /**
     * 死信队列
     */
    public static final String DLX_ENROLL_FAIL_QUEUE = "dlx.enroll.fail.queue";

    // ==================== 路由键定义 ====================
    
    public static final String ENROLL_SUCCESS_ROUTING_KEY = "enroll.success";
    public static final String ENROLL_FAIL_ROUTING_KEY = "enroll.fail";
    public static final String ENROLL_PROCESS_ROUTING_KEY = "enroll.process";
    public static final String STUDENT_NOTIFY_ROUTING_KEY = "notify.student";
    public static final String TEACHER_NOTIFY_ROUTING_KEY = "notify.teacher";
    public static final String LOG_ROUTING_KEY = "log.operate";
    public static final String ATTENDANCE_ROUTING_KEY = "attendance.update";
    public static final String DLX_ENROLL_FAIL_ROUTING_KEY = "dlx.enroll.fail";

    // ==================== 创建交换机 ====================

    @Bean
    public DirectExchange enrollmentExchange() {
        return new DirectExchange(ENROLLMENT_EXCHANGE, true, false);
    }

    @Bean
    public TopicExchange notificationExchange() {
        return new TopicExchange(NOTIFICATION_EXCHANGE, true, false);
    }

    @Bean
    public FanoutExchange logExchange() {
        return new FanoutExchange(LOG_EXCHANGE, true, false);
    }

    @Bean
    public DirectExchange attendanceExchange() {
        return new DirectExchange(ATTENDANCE_EXCHANGE, true, false);
    }

    @Bean
    public DirectExchange dlxExchange() {
        return new DirectExchange(DLX_EXCHANGE, true, false);
    }

    // ==================== 创建队列 ====================

    @Bean
    public Queue enrollSuccessQueue() {
        return QueueBuilder.durable(ENROLL_SUCCESS_QUEUE).build();
    }

    @Bean
    public Queue enrollFailQueue() {
        return QueueBuilder.durable(ENROLL_FAIL_QUEUE).build();
    }

    @Bean
    public Queue enrollProcessQueue() {
        return QueueBuilder.durable(ENROLL_PROCESS_QUEUE).build();
    }

    @Bean
    public Queue studentNotificationQueue() {
        return QueueBuilder.durable(STUDENT_NOTIFICATION_QUEUE).build();
    }

    @Bean
    public Queue teacherNotificationQueue() {
        return QueueBuilder.durable(TEACHER_NOTIFICATION_QUEUE).build();
    }

    @Bean
    public Queue operateLogQueue() {
        return QueueBuilder.durable(OPERATE_LOG_QUEUE).build();
    }

    @Bean
    public Queue attendanceStatsQueue() {
        return QueueBuilder.durable(ATTENDANCE_STATS_QUEUE).build();
    }

    @Bean
    public Queue dlxEnrollFailQueue() {
        return QueueBuilder.durable(DLX_ENROLL_FAIL_QUEUE).build();
    }

    // ==================== 绑定队列到交换机 ====================

    @Bean
    public Binding enrollSuccessBinding() {
        return BindingBuilder.bind(enrollSuccessQueue())
                .to(enrollmentExchange())
                .with(ENROLL_SUCCESS_ROUTING_KEY);
    }

    @Bean
    public Binding enrollFailBinding() {
        return BindingBuilder.bind(enrollFailQueue())
                .to(enrollmentExchange())
                .with(ENROLL_FAIL_ROUTING_KEY);
    }

    @Bean
    public Binding enrollProcessBinding() {
        return BindingBuilder.bind(enrollProcessQueue())
                .to(enrollmentExchange())
                .with(ENROLL_PROCESS_ROUTING_KEY);
    }

    @Bean
    public Binding studentNotificationBinding() {
        return BindingBuilder.bind(studentNotificationQueue())
                .to(notificationExchange())
                .with(STUDENT_NOTIFY_ROUTING_KEY);
    }

    @Bean
    public Binding teacherNotificationBinding() {
        return BindingBuilder.bind(teacherNotificationQueue())
                .to(notificationExchange())
                .with(TEACHER_NOTIFY_ROUTING_KEY);
    }

    @Bean
    public Binding operateLogBinding() {
        return BindingBuilder.bind(operateLogQueue()).to(logExchange());
    }

    @Bean
    public Binding attendanceStatsBinding() {
        return BindingBuilder.bind(attendanceStatsQueue())
                .to(attendanceExchange())
                .with(ATTENDANCE_ROUTING_KEY);
    }

    @Bean
    public Binding dlxEnrollFailBinding() {
        return BindingBuilder.bind(dlxEnrollFailQueue())
                .to(dlxExchange())
                .with(DLX_ENROLL_FAIL_ROUTING_KEY);
    }

    // ==================== 配置 RabbitTemplate ====================

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        
        // 开启消息到达交换机的确认
        template.setConfirmCallback((correlationData, ack, cause) -> {
            if (!ack) {
                System.err.println("消息发送到交换机失败: " + cause);
            }
        });
        
        // 开启消息从交换机路由到队列失败的回调
        template.setReturnsCallback(returned -> {
            System.err.println("消息路由到队列失败: " + returned.getMessage());
        });
        
        return template;
    }
}
