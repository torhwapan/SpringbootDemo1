# 快速开始指南

## 项目介绍

本项目演示了如何在 Spring Boot 中绕过 `server.servlet.context-path` 配置，使特定接口可以直接通过根路径访问。

## 环境要求

- JDK 11+
- Maven 3.6+

## 快速启动

### 1. 克隆或下载项目

```bash
cd d:\Professional\myCode\cursor\Springboot
```

### 2. 编译项目

```bash
mvn clean package
```

### 3. 启动应用

```bash
mvn spring-boot:run
```

或者：

```bash
java -jar target/springboot-contextpath-demo-1.0.0-SNAPSHOT.jar
```

### 4. 验证应用启动

看到以下日志表示启动成功：

```
Tomcat started on port(s): 8080 (http) with context path '/test'
Started Application in X.XXX seconds
```

## 接口测试

### 方式一：使用浏览器

1. 打开浏览器，访问：http://localhost:8080/test/user
2. 访问：http://localhost:8080/passer （绕过 context-path）
3. 访问：http://localhost:8080/test/passer （正常访问）

### 方式二：使用 curl 命令

**Windows PowerShell:**

```powershell
# 测试普通接口（需要 context-path）
curl http://localhost:8080/test/user

# 测试绕过 context-path 的接口
curl http://localhost:8080/passer

# 测试 passer 接口的正常访问
curl http://localhost:8080/test/passer
```

**Linux/Mac:**

```bash
# 测试普通接口（需要 context-path）
curl http://localhost:8080/test/user

# 测试绕过 context-path 的接口
curl http://localhost:8080/passer

# 测试 passer 接口的正常访问
curl http://localhost:8080/test/passer
```

### 方式三：使用测试脚本

**Windows PowerShell:**

```powershell
.\test-api.ps1
```

**Linux/Mac:**

```bash
chmod +x test-api.sh
./test-api.sh
```

## 预期结果

### 1. 普通接口（/test/user）

**请求：** `GET http://localhost:8080/test/user`

**响应：**
```json
{
  "code": 200,
  "message": "success",
  "data": "这是 user 接口，需要通过 /test/user 访问",
  "accessPath": "http://localhost:8080/test/user"
}
```

### 2. 绕过 context-path 的接口（/passer）

**请求：** `GET http://localhost:8080/passer`

**响应：**
```json
{
  "code": 200,
  "message": "success",
  "data": "这是 passer 接口，通过自定义 Servlet 绕过了 context-path",
  "accessPath": "http://localhost:8080/passer (直接访问，无需 /test 前缀)",
  "method": "GET",
  "requestURI": "/passer",
  "contextPath": ""
}
```

### 3. passer 接口的正常访问（/test/passer）

**请求：** `GET http://localhost:8080/test/passer`

**响应：**
```json
{
  "code": 200,
  "message": "success",
  "data": "这是 passer 接口，可以通过 /passer 或 /test/passer 访问",
  "accessPath1": "http://localhost:8080/passer (绕过 context-path)",
  "accessPath2": "http://localhost:8080/test/passer (正常访问)"
}
```

## 核心实现说明

### 配置文件（application.yml）

```yaml
server:
  port: 8080
  servlet:
    context-path: /test  # 全局 context-path 配置
```

### 关键代码

#### 1. ServletConfig.java

通过自定义 `TomcatServletWebServerFactory`，在 Tomcat 中添加 ROOT Context：

```java
@Bean
public ConfigurableServletWebServerFactory webServerFactory() {
    TomcatServletWebServerFactory factory = new TomcatServletWebServerFactory() {
        @Override
        protected void prepareContext(Host host, ServletContextInitializer[] initializers) {
            super.prepareContext(host, initializers);
            
            // 创建 ROOT Context（路径为 ""）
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

#### 2. BypassContextPathServlet.java

自定义 Servlet 处理绕过 context-path 的请求：

```java
public class BypassContextPathServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) {
        // 处理请求，返回 JSON 响应
        // ...
    }
}
```

## 实际应用场景

1. **第三方回调接口**：某些第三方系统的回调地址不支持 context-path
2. **健康检查接口**：监控系统需要直接访问 `/health` 等端点
3. **静态资源**：某些静态资源需要从根路径访问
4. **向后兼容**：系统升级后需要保持旧的 API 路径

## 常见问题

### Q1: 如何添加更多绕过 context-path 的接口？

**方法一：** 在同一个 ROOT Context 中添加更多 Servlet

```java
// 在 ServletConfig 的 prepareContext 方法中添加
Wrapper wrapper2 = Tomcat.addServlet(rootContext, 
        "anotherServlet", new AnotherServlet());
rootContext.addServletMappingDecoded("/another", "anotherServlet");
```

**方法二：** 在同一个 Servlet 中处理多个路径

```java
rootContext.addServletMappingDecoded("/passer", "bypassServlet");
rootContext.addServletMappingDecoded("/another", "bypassServlet");
```

然后在 Servlet 中根据路径分发：

```java
String path = req.getRequestURI();
if ("/passer".equals(path)) {
    // 处理 passer 请求
} else if ("/another".equals(path)) {
    // 处理 another 请求
}
```

### Q2: 如何在自定义 Servlet 中使用 Spring Bean？

在 Servlet 的 `init()` 方法中获取 Spring 上下文：

```java
@Override
public void init() throws ServletException {
    super.init();
    WebApplicationContext context = WebApplicationContextUtils
            .getWebApplicationContext(getServletContext());
    
    // 获取 Spring Bean
    if (context != null) {
        myService = context.getBean(MyService.class);
    }
}
```

### Q3: 这种方式有安全风险吗？

- 绕过 context-path 可能绕过某些基于路径的安全配置
- 建议仅对必要的接口使用此方案
- 在 Servlet 中添加额外的权限验证
- 记录访问日志以便审计

### Q4: 性能影响如何？

- 几乎没有性能影响
- 直接注册到 Tomcat，不经过 Spring MVC 的 DispatcherServlet
- 某些场景下性能甚至更好

### Q5: 如何切换到 Filter 方案？

1. 注释掉 `ServletConfig.webServerFactory()` 方法上的 `@Bean` 注解
2. 取消 `FilterConfig.bypassContextPathFilter()` 方法上的 `@Bean` 注释
3. 重启应用

## 技术栈

- **Spring Boot**: 2.2.6.RELEASE
- **Java**: 11
- **Maven**: 3.6+
- **Tomcat**: 9.0.33 (Embedded)

## 目录结构

```
src/main/java/com/example/demo/
├── Application.java                  # 主启动类
├── config/
│   ├── ServletConfig.java           # Servlet 配置（方案一）
│   └── FilterConfig.java            # Filter 配置（方案二，未启用）
├── controller/
│   ├── UserController.java          # 普通 Controller
│   └── PasserController.java        # 可绕过 context-path 的 Controller
├── servlet/
│   └── BypassContextPathServlet.java # 自定义 Servlet
└── filter/
    └── BypassContextPathFilter.java  # 自定义 Filter（未启用）
```

## 更多帮助

如有问题，请查看：
- [README.md](README.md) - 详细说明文档
- [代码注释](src/main/java/com/example/demo/) - 所有类都有详细注释

## 许可证

MIT License
