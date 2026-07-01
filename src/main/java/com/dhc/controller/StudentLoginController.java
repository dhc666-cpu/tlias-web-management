package com.dhc.controller;



import com.dhc.pojo.LoginInfo;
import com.dhc.pojo.Result;
import com.dhc.pojo.Student;
import com.dhc.service.RedisService;
import com.dhc.service.StudentService;
import com.dhc.utils.JwtUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
public class StudentLoginController {

    @Autowired
    private StudentService studentService;

    @Autowired
    private RedisService redisService;

    /*
    * 学生登录
    * */
    @PostMapping("/student/login")
    public Result login(@RequestBody Student student){
        log.info("学生登录：{}", student.getNo());
        
        // 1. 验证学生用户名密码（需要在StudentService中实现）
        Student s = studentService.login(student);
        
        if(s != null){
            // 2. 生成JWT令牌，job设置为6（学生）
            Map<String,Object> claims = new HashMap<>();
            claims.put("id", s.getId());
            claims.put("username", s.getNo()); // 学号作为用户名
            claims.put("job", 6); // 学生角色
            
            String token = JwtUtils.generateToken(claims);
            
            // 3. 存入Redis
            String redisKey = "token:" + s.getId();
            redisService.set(redisKey, token, 24 * 60 * 60);
            
            return Result.success(new LoginInfo(s.getId(), s.getNo(), s.getName(), token));
        } else {
            return Result.error("学号或密码错误");
        }
    }
}
