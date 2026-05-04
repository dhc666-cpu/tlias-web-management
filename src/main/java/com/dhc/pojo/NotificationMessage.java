package com.dhc.pojo;



import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NotificationMessage implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private Integer receiverId;
    private String receiverName;
    private String receiverType; // STUDENT 或 TEACHER
    private String title;
    private String content;
    private String type; // ENROLLMENT, ATTENDANCE, SYSTEM
    private LocalDateTime sendTime;
}
