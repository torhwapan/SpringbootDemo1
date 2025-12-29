# Spring Boot Context Path 绕过方案

## 项目说明

本项目演示了如何在 Spring Boot 中绕过 `server.servlet.context-path` 配置，使特定接口可以直接通过根路径访问。

## 问题描述

当在 `application.yml` 中配置了：
```yaml
server:
  servlet:
    context-path: /test
```

所有接口都需要通过 `/test` 前缀访问，例如：
- `http://localhost:8080/test/user` ✅
- `http://localhost:8080/user` ❌

但有时我们需要某些特殊接口可以直接通过根路径访问，同时其他接口仍保持 context-path 限制。

## 解决方案

本项目提供了 **三种解决方案**，目前已启用方案一（推荐）：

### 方案一：自定义 Tomcat 配置 - 添加 ROOT Context（已启用✅）

**文件位置：**
- `ServletConfig.java` - Tomcat 自定义配置
- `BypassContextPathServlet.java` - 自定义 Servlet 实现

**原理：**
通过自定义 `TomcatServletWebServerFactory`，在 Tomcat 启动时额外添加一个 ROOT Context（路径为 ""），并在其中注册 Servlet。这个 ROOT Context 不受 Spring Boot 的 `context-path` 配置影响。

**核心实现：**
```java
@Bean
public ConfigurableServletWebServerFactory webServerFactory() {
    TomcatServletWebServerFactory factory = new TomcatServletWebServerFactory() {
        @Override
        protected void prepareContext(org.apache.catalina.Host host, 
                ServletContextInitializer[] initializers) {
            super.prepareContext(host, initializers);
            
            // 创建 ROOT Context
            Context rootContext = new StandardContext();
            rootContext.setPath("");
            host.addChild(rootContext);
            
            // 在 ROOT Context 中注册 Servlet
            Wrapper wrapper = Tomcat.addServlet(rootContext, 
                    "bypassServlet", new BypassContextPathServlet());
            rootContext.addServletMappingDecoded("/passer", "bypassServlet");
        }
    };
    return factory;
}
```

**优点：**
- ✅ 完全独立于 Spring MVC
- ✅ 不影响其他请求的处理
- ✅ 真正绕过 context-path 限制
- ✅ 性能最优
- ✅ 已验证可用

**缺点：**
- ❌ 需要单独编写业务逻辑
- ❌ 无法使用 Spring MVC 的特性
- ❌ 代码相对复杂

**访问方式：**
- `http://localhost:8080/passer` ✅（绕过 context-path，通过自定义 Servlet）
- `http://localhost:8080/test/passer` ✅（通过 PasserController）

---

### 方案二：Filter 转发（推荐，需手动启用）

**文件位置：**
- `FilterConfig.java` - Filter 注册配置
- `BypassContextPathFilter.java` - 自定义 Filter 实现

**原理：**
通过 Filter 拦截根路径请求，然后转发到带有 context-path 的路径，复用现有的 Controller。

**优点：**
- 可以复用现有的 Controller 代码
- 保持 Spring MVC 的所有特性
- 易于维护和扩展
- 支持 Spring 的依赖注入

**缺点：**
- 需要经过 Filter 链，略微影响性能

**如何启用：**
1. 注释掉 `ServletConfig.bypassContextPathServlet()` 方法上的 `@Bean` 注解
2. 取消 `FilterConfig.bypassContextPathFilter()` 方法上的 `@Bean` 注释

**访问方式：**
- `http://localhost:8080/passer` ✅（绕过 context-path，转发到 Controller）
- `http://localhost:8080/test/passer` ✅（直接访问 Controller）

---

## 项目结构

```
src/main/java/com/example/demo/
├── Application.java                          # 主启动类
├── config/
│   ├── ServletConfig.java                    # Servlet 配置（方案一）
│   └── FilterConfig.java                     # Filter 配置（方案二）
├── controller/
│   ├── UserController.java                   # 普通 Controller（需要 context-path）
│   └── PasserController.java                 # 特殊 Controller（可绕过 context-path）
├── servlet/
│   └── BypassContextPathServlet.java         # 自定义 Servlet（方案一）
└── filter/
    └── BypassContextPathFilter.java          # 自定义 Filter（方案二）

src/main/resources/
└── application.yml                            # 配置文件
```

## 接口测试

### 1. 普通接口（需要 context-path）

```bash
# 正确访问
curl http://localhost:8080/test/user

# 错误访问（404）
curl http://localhost:8080/user
```

### 2. 特殊接口（可绕过 context-path）

```bash
# 方式一：绕过 context-path（方案一或方案二）
curl http://localhost:8080/passer

# 方式二：正常访问（通过 Controller）
curl http://localhost:8080/test/passer
```

## 运行项目

### 1. 编译项目

```bash
mvn clean package
```

### 2. 运行项目

```bash
mvn spring-boot:run
```

或者：

```bash
java -jar target/springboot-contextpath-demo-1.0.0-SNAPSHOT.jar
```

### 3. 访问测试

- 普通接口：http://localhost:8080/test/user
- 特殊接口（绕过）：http://localhost:8080/passer
- 特殊接口（正常）：http://localhost:8080/test/passer

## 扩展使用

### 添加更多绕过 context-path 的接口

#### 方案一（Servlet）：

在 `ServletConfig.java` 中添加更多 ServletRegistrationBean：

```java
@Bean
public ServletRegistrationBean<AnotherServlet> anotherServlet() {
    ServletRegistrationBean<AnotherServlet> registration = 
            new ServletRegistrationBean<>();
    registration.setServlet(new AnotherServlet());
    registration.addUrlMappings("/another");  // 新的绕过路径
    registration.setName("anotherServlet");
    registration.setLoadOnStartup(1);
    return registration;
}
```

#### 方案二（Filter）：

在 `BypassContextPathFilter.java` 的 `doFilter` 方法中添加更多判断：

```java
if ("/passer".equals(requestURI) || "/another".equals(requestURI)) {
    // 转发逻辑
    String targetPath = requestURI.substring(1); // 去掉开头的 /
    request.getRequestDispatcher(contextPath + "/" + targetPath)
           .forward(wrappedRequest, response);
    return;
}
```

## 技术栈

- Spring Boot 2.2.6.RELEASE
- Java 11
- Maven

## 注意事项

1. **方案选择**：
   - 如果业务逻辑简单，选择方案一（Servlet）
   - 如果需要复用 Controller 和 Spring 特性，选择方案二（Filter）

2. **同时只能启用一个方案**，否则会产生冲突

3. **安全性考虑**：绕过 context-path 可能会带来安全风险，建议：
   - 仅对特定的、必要的接口使用
   - 添加额外的权限验证
   - 记录访问日志

4. **性能影响**：
   - 方案一（Servlet）：无额外开销
   - 方案二（Filter）：每次请求都会经过 Filter，但影响很小

## 推荐方案

**推荐使用方案二（Filter 转发）**，原因：
- ✅ 可以复用 Controller 代码
- ✅ 保持统一的异常处理
- ✅ 支持 Spring 的拦截器和过滤器链
- ✅ 易于维护和扩展
- ✅ 更符合 Spring Boot 的设计理念
