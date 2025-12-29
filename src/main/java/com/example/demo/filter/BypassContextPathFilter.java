package com.example.demo.filter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletRequestWrapper;
import java.io.IOException;

/**
 * 绕过 Context Path 的过滤器（方案二）
 * 
 * 这个过滤器可以将特定的根路径请求转发到带有 context-path 的路径
 * 这样可以复用现有的 Spring MVC Controller，而不需要单独写 Servlet
 * 
 * 优点：
 * 1. 可以复用现有的 Controller 逻辑
 * 2. 保持统一的异常处理和拦截器机制
 * 3. 不需要单独维护业务逻辑代码
 */
public class BypassContextPathFilter implements Filter {

    private static final Logger logger = LoggerFactory.getLogger(BypassContextPathFilter.class);

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        logger.info("BypassContextPathFilter 初始化完成");
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) 
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        String requestURI = httpRequest.getRequestURI();
        String contextPath = httpRequest.getContextPath();

        logger.debug("请求URI: {}, Context Path: {}", requestURI, contextPath);

        // 如果请求路径是 /passer（不含 context-path）
        // 则包装请求，将其伪装成 /test/passer
        if ("/passer".equals(requestURI)) {
            logger.info("检测到绕过 context-path 的请求: {}", requestURI);
            
            // 创建包装后的请求，修改 URI 和 ServletPath
            HttpServletRequest wrappedRequest = new HttpServletRequestWrapper(httpRequest) {
                @Override
                public String getRequestURI() {
                    // 返回包含 context-path 的完整路径
                    return contextPath + "/passer";
                }

                @Override
                public String getServletPath() {
                    // 返回 Servlet 路径
                    return "/passer";
                }

                @Override
                public String getContextPath() {
                    // 返回 context-path
                    return contextPath;
                }
            };

            // 转发到真实的 Controller
            request.getRequestDispatcher(contextPath + "/passer").forward(wrappedRequest, response);
            return;
        }

        // 其他请求正常处理
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        logger.info("BypassContextPathFilter 销毁");
    }
}
