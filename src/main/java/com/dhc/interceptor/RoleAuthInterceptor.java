package com.dhc.interceptor;



import com.dhc.anno.RequireRole;
import com.dhc.utils.CurrentHolder;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Arrays;

/*
* 角色权限拦截器 - 基于@RequireRole注解进行权限控制
* */
@Slf4j
@Component
public class RoleAuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        
        // 1. 判断是否是方法级别的处理器
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        HandlerMethod handlerMethod = (HandlerMethod) handler;

        // 2. 检查方法上是否有@RequireRole注解
        RequireRole methodAnnotation = handlerMethod.getMethodAnnotation(RequireRole.class);
        
        // 3. 如果方法上没有，检查类上是否有
        if (methodAnnotation == null) {
            methodAnnotation = handlerMethod.getBeanType().getAnnotation(RequireRole.class);
        }

        // 4. 如果没有@RequireRole注解，说明不需要权限控制，直接放行
        if (methodAnnotation == null) {
            return true;
        }

        // 5. 获取当前用户的角色
        Integer currentJob = CurrentHolder.getCurrentJob();
        if (currentJob == null) {
            log.warn("用户未登录或Token中缺少职位信息");
            response.setStatus(401);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":0,\"msg\":\"请先登录\"}");
            return false;
        }

        // 6. 检查当前用户的角色是否在允许的列表中
        int[] allowedRoles = methodAnnotation.value();
        boolean hasPermission = Arrays.stream(allowedRoles).anyMatch(role -> role == currentJob);

        if (!hasPermission) {
            log.warn("用户{}（职位={}）无权访问该接口，需要的角色：{}", 
                    CurrentHolder.getCurrentId(), currentJob, Arrays.toString(allowedRoles));
            response.setStatus(403);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":0,\"msg\":\"没有权限访问该功能\"}");
            return false;
        }

        log.info("用户{}（职位={}）通过权限验证", CurrentHolder.getCurrentId(), currentJob);
        return true;
    }
}
