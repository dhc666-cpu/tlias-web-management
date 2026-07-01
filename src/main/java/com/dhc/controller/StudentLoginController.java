package com.dhc.controller;



import com.dhc.pojo.LoginInfo;
import com.dhc.pojo.Result;
import com.dhc.pojo.Student;
import com.dhc.service.RedisService;
import com.dhc.service.StudentService;
import com.dhc.utils.LoginHelper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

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
        log.info("学生登录：{}", student);
        
        Student s = studentService.login(student);
        
        if(s != null){
            LoginInfo loginInfo = LoginHelper.createLoginInfo(
                    s.getId(), s.getNo(), s.getName(), 6, redisService);
            return Result.success(loginInfo);
        } else {
            return Result.error("学号或密码错误");
        }
    }
}
