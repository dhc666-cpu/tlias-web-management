package com.dhc.pojo;



import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EnrollmentMessage implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private Integer studentId;
    private String studentName;
    private String studentNo;
    private Integer courseId;
    private String courseName;
    private LocalDateTime enrollTime;
    private String status; // SUCCESS 或 FAIL
    private String message;
}
