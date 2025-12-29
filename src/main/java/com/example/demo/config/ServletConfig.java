package com.example.demo.config;

import com.example.demo.servlet.BypassContextPathServlet;
import org.apache.catalina.Context;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.web.embedded.tomcat.TomcatServletWebServerFactory;
import org.springframework.boot.web.servlet.server.ConfigurableServletWebServerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.File;

/**
 * Servlet 配置类
 * 用于注册自定义的 Servlet，绕过 Spring Boot 的 context-path 配置
 * 
 * 核心思路：
 * Spring Boot 的 context-path 配置会影响主应用上下文
 * 我们通过自定义 TomcatServletWebServerFactory，在 Tomcat 启动时
 * 额外添加一个 ROOT Context（根上下文），并在其中注册 Servlet
 * 
 * 注意：当前已禁用，使用 Filter 方案代替
 */
@Configuration
public class ServletConfig {

    @Value("${bypass.paths:/passer}")
    private String bypassPaths;

    /**
     * 自定义 Tomcat 服务器工厂
     * 在 Tomcat 中添加额外的 ROOT Context 来承载需要绕过 context-path 的 Servlet
     */
    @Bean
    public ConfigurableServletWebServerFactory webServerFactory() {
        TomcatServletWebServerFactory factory = new TomcatServletWebServerFactory() {
            @Override
            protected void prepareContext(org.apache.catalina.Host host, 
                    org.springframework.boot.web.servlet.ServletContextInitializer[] initializers) {
                super.prepareContext(host, initializers);
                
                // 在 Tomcat 的 Host 中添加一个 ROOT Context
                // 这个 Context 的路径为 ""，不受 Spring Boot 的 context-path 影响
                Context rootContext = null;
                
                // 检查是否已经存在 ROOT Context
                org.apache.catalina.Container child = host.findChild("");
                if (child instanceof Context) {
                    rootContext = (Context) child;
                } else {
                    // 不存在则创建新的 ROOT Context
                    rootContext = new org.apache.catalina.core.StandardContext();
                    rootContext.setPath("");
                    rootContext.setDocBase(new File(".").getAbsolutePath());
                    rootContext.addLifecycleListener(
                            new org.apache.catalina.startup.Tomcat.FixContextListener());
                    host.addChild(rootContext);
                }
                
                // 从配置文件读取需要绕过的路径（支持多个，用逗号分隔）
                String[] paths = bypassPaths.split(",");
                for (String path : paths) {
                    path = path.trim();
                    if (path.isEmpty()) {
                        continue;
                    }
                    
                    // 确保路径以 / 开头
                    if (!path.startsWith("/")) {
                        path = "/" + path;
                    }
                    
                    // 在 ROOT Context 中添加 Servlet
                    String servletName = "bypass" + path.replace("/", "") + "Servlet";
                    org.apache.catalina.Wrapper wrapper = 
                            org.apache.catalina.startup.Tomcat.addServlet(
                                    rootContext, servletName, 
                                    new BypassContextPathServlet());
                    
                    // 设置启动加载
                    wrapper.setLoadOnStartup(1);
                    
                    // 映射 URL 到 Servlet
                    rootContext.addServletMappingDecoded(path, servletName);
                }
            }
        };
        
        return factory;
    }
}
