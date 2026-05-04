package com.dhc.interceptor;



import com.dhc.mapper.StudentMapper;
import com.dhc.pojo.Student;
import com.dhc.utils.CurrentHolder;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/*
* 学生权限拦截器 - 确保只有学生才能访问选课功能
* */
@Slf4j
@Component
public class StudentAuthInterceptor implements HandlerInterceptor {

    @Autowired
    private StudentMapper studentMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 1. 从ThreadLocal中获取当前用户ID
        Integer userId = CurrentHolder.getCurrentId();
        if (userId == null) {
            log.warn("用户未登录，拒绝访问");
            response.setStatus(401);
            return false;
        }

        // 2. 检查该用户是否是学生
        Student student = studentMapper.getById(userId);
        if (student == null) {
            log.warn("用户{}不是学生，无权访问选课功能", userId);
            response.setStatus(403); // 403 Forbidden
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":0,\"msg\":\"只有学生才能访问选课功能\"}");
            return false;
        }

        log.info("学生{}通过权限验证", userId);
        return true;
    }
}
