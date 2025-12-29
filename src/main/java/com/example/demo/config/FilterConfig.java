package com.example.demo.config;

import com.example.demo.filter.BypassContextPathFilter;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Filter 配置类
 * 
 * 提供第二种解决方案：通过 Filter 转发请求
 * 如果你想使用这种方案，请注释掉 ServletConfig 中的 Bean，并启用这个配置
 */
@Configuration
public class FilterConfig {

    /**
     * 注册绕过 Context Path 的过滤器（方案二：推荐）
     * 
     * 这种方式的优点：
     * 1. 可以复用现有的 Controller 代码
     * 2. 保持统一的 Spring MVC 特性（拦截器、异常处理等）
     * 3. 更容易维护和扩展
     * 
     * 使用方法：
     * 1. 注释掉 ServletConfig.bypassContextPathServlet() 方法上的 @Bean 注解
     * 2. 取消下面方法的注释
     */
    // @Bean
    public FilterRegistrationBean<BypassContextPathFilter> bypassContextPathFilter() {
        FilterRegistrationBean<BypassContextPathFilter> registration = 
                new FilterRegistrationBean<>();
        
        // 设置 Filter 实例
        registration.setFilter(new BypassContextPathFilter());
        
        // 设置 URL 匹配模式
        // /* 表示拦截所有请求，在 Filter 内部判断是否需要处理
        registration.addUrlPatterns("/*");
        
        // 设置 Filter 名称
        registration.setName("bypassContextPathFilter");
        
        // 设置优先级（数字越小优先级越高）
        registration.setOrder(1);
        
        return registration;
    }
}
