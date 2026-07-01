package com.dhc.filter;

import com.dhc.service.RedisService;
import com.dhc.utils.CurrentHolder;
import com.dhc.utils.JwtUtils;
import io.jsonwebtoken.Claims;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
/*
* 令牌校验过滤器
* */
@WebFilter(urlPatterns = "/*")
@Slf4j
@Component
public class TokenFilter implements Filter {

    @Autowired
    private RedisService redisService;
    
    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;
        
        //1.获取到请求路径
        String requestURI = request.getRequestURI(); // /employee/login
        //2.判断是否是登录请求，如果路径中包含/login，说明是登录操作，放行
        if(requestURI.contains("/login")){
            log.info("登录操作，放行：{}",requestURI);
            filterChain.doFilter(request,response);
            return;
        }

        /*if("/enrollments/enroll".equals(requestURI)){
            log.info("学生选课接口，暂时放行（压力测试）：{}",requestURI);
            filterChain.doFilter(request,response);
            return;
        }*/

        //3.获取请求头中的token
        String token = request.getHeader("token");
        log.info("收到请求：{}，token：{}", requestURI, token);
        //4.判断token是否存在，如果不存在，说明用户没有登录，返回错误信息（响应401状态码）
        if(token == null || token.isEmpty()){
            log.info("令牌为空，用户未登录，响应401");
            response.setStatus(401);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":0,\"msg\":\"未登录，请先登录\"}");
            return;
        }
        // 5. 如果token存在，校验令牌
        try {
            Claims claims = JwtUtils.parseToken(token);
            Integer empId = Integer.valueOf(claims.get("id").toString());
            Integer job = claims.get("job") != null ? Integer.valueOf(claims.get("job").toString()) : null;
            log.info("解析token成功，empId：{}，job：{}", empId, job);

            // 6. 从Redis中检查token是否存在且有效
            String redisKey = "token:" + empId;
            Object storedToken = redisService.get(redisKey);
            log.info("Redis中存储的token：{}", storedToken);
            if (storedToken == null || !storedToken.equals(token)) {
                log.info("令牌在Redis中不存在或已过期，响应401");
                response.setStatus(401);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":0,\"msg\":\"登录已过期，请重新登录\"}");
                return;
            }

            // 7. 延长token在Redis中的过期时间
            redisService.expire(redisKey, 24 * 60 * 60);
            log.info("延长token过期时间成功");

            CurrentHolder.setCurrentId(empId);
            CurrentHolder.setCurrentJob(job);
            log.info("当前用户id为：{}，职位为：{}", empId, job);
        } catch (Exception e) {
            log.warn("令牌非法，响应401，错误：{}", e.getMessage());
            response.setStatus(401);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":0,\"msg\":\"令牌无效，请重新登录\"}");
            return;
        }
        // 8. 如果校验成功，说明用户已经登录，放行
        log.info("令牌合法，放行");
        filterChain.doFilter(request,response);

        // 9. 删除ThreadLocal中的数据
        CurrentHolder.remove();
    }
}
