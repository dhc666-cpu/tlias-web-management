package com.dhc.pojo;



import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EnrollRequest implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private Integer studentId;
    private Integer courseId;
}
