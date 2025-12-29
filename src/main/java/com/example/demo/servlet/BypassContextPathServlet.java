package com.example.demo.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.context.support.WebApplicationContextUtils;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.Map;

/**
 * 自定义 Servlet 来绕过 context-path
 * 这个 Servlet 直接注册在根路径下，不受 Spring MVC 的 context-path 影响
 */
public class BypassContextPathServlet extends HttpServlet {

    private ObjectMapper objectMapper;

    @Override
    public void init() throws ServletException {
        super.init();
        // 获取 Spring 应用上下文（如果需要注入 Spring Bean）
        WebApplicationContext context = WebApplicationContextUtils
                .getWebApplicationContext(getServletContext());
        
        // 初始化 JSON 转换器
        if (context != null && context.containsBean("objectMapper")) {
            this.objectMapper = context.getBean(ObjectMapper.class);
        } else {
            this.objectMapper = new ObjectMapper();
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) 
            throws ServletException, IOException {
        handleRequest(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) 
            throws ServletException, IOException {
        handleRequest(req, resp);
    }

    private void handleRequest(HttpServletRequest req, HttpServletResponse resp) 
            throws IOException {
        // 设置响应类型
        resp.setContentType("application/json;charset=UTF-8");
        resp.setCharacterEncoding("UTF-8");

        // 构建响应数据
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", "这是 passer 接口，通过自定义 Servlet 绕过了 context-path");
        result.put("accessPath", "http://localhost:8080/passer (直接访问，无需 /test 前缀)");
        result.put("method", req.getMethod());
        result.put("requestURI", req.getRequestURI());
        result.put("contextPath", req.getContextPath());

        // 输出 JSON 响应
        PrintWriter writer = resp.getWriter();
        writer.write(objectMapper.writeValueAsString(result));
        writer.flush();
    }
}
