package com.dhc.config;

import com.dhc.interceptor.DemoInterceptor;
import com.dhc.interceptor.RoleAuthInterceptor;
import com.dhc.interceptor.TokenInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;


/*
* 配置类
* */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    private RoleAuthInterceptor roleAuthInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 角色权限拦截器 - 拦截所有请求，由注解控制具体权限
        registry.addInterceptor(roleAuthInterceptor)
                .addPathPatterns("/**");
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        // 配置CORS，允许跨域请求
        registry.addMapping("/**")
                .allowedOrigins("localhost:3001")  // 允许所有来源
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")  // 允许的HTTP方法
                .allowedHeaders("*")  // 允许所有请求头
                .allowCredentials(true)  // 允许携带凭证
                .maxAge(3600);  // 预检请求的缓存时间
    }
}
