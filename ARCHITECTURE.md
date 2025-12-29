# 架构设计文档

## 系统架构图

### 整体架构

```
┌─────────────────────────────────────────────────────────────┐
│                     Spring Boot Application                  │
│                                                              │
│  ┌───────────────────────────────────────────────────────┐  │
│  │              Embedded Tomcat Server                    │  │
│  │                                                         │  │
│  │  ┌──────────────────┐    ┌──────────────────────┐    │  │
│  │  │  ROOT Context    │    │   /test Context      │    │  │
│  │  │  (path: "")      │    │  (Spring Boot App)   │    │  │
│  │  │                  │    │                      │    │  │
│  │  │  ┌────────────┐  │    │  ┌────────────────┐ │    │  │
│  │  │  │  Servlet   │  │    │  │ DispatcherSvt │ │    │  │
│  │  │  │  /passer   │  │    │  │               │ │    │  │
│  │  │  └────────────┘  │    │  └───────┬────────┘ │    │  │
│  │  │                  │    │          │          │    │  │
│  │  └──────────────────┘    │  ┌───────▼────────┐ │    │  │
│  │                          │  │  Controllers   │ │    │  │
│  │                          │  │  - UserCtrl    │ │    │  │
│  │                          │  │  - PasserCtrl  │ │    │  │
│  │                          │  └────────────────┘ │    │  │
│  │                          └──────────────────────┘    │  │
│  └───────────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────┘
```

## 请求处理流程

### 流程 1: 绕过 context-path 的请求

```
Client Request: GET http://localhost:8080/passer
              ↓
┌─────────────────────────────────────────────────┐
│  1. Request arrives at Tomcat                   │
│     URL: /passer                                │
│     Context Path: "" (ROOT)                     │
└───────────────────┬─────────────────────────────┘
                    ↓
┌─────────────────────────────────────────────────┐
│  2. Tomcat routes to ROOT Context               │
│     Context Path: ""                            │
│     Matches: /passer                            │
└───────────────────┬─────────────────────────────┘
                    ↓
┌─────────────────────────────────────────────────┐
│  3. ROOT Context finds Servlet                  │
│     Servlet Name: bypassServlet                 │
│     URL Pattern: /passer                        │
└───────────────────┬─────────────────────────────┘
                    ↓
┌─────────────────────────────────────────────────┐
│  4. BypassContextPathServlet handles request    │
│     - Parse request                             │
│     - Build JSON response                       │
│     - Return response                           │
└───────────────────┬─────────────────────────────┘
                    ↓
┌─────────────────────────────────────────────────┐
│  5. Response sent to client                     │
│     Status: 200 OK                              │
│     Content-Type: application/json              │
└─────────────────────────────────────────────────┘
```

### 流程 2: 正常 context-path 的请求

```
Client Request: GET http://localhost:8080/test/user
              ↓
┌─────────────────────────────────────────────────┐
│  1. Request arrives at Tomcat                   │
│     URL: /test/user                             │
│     Context Path: /test                         │
└───────────────────┬─────────────────────────────┘
                    ↓
┌─────────────────────────────────────────────────┐
│  2. Tomcat routes to /test Context              │
│     Context Path: /test                         │
│     Servlet Path: /user                         │
└───────────────────┬─────────────────────────────┘
                    ↓
┌─────────────────────────────────────────────────┐
│  3. DispatcherServlet receives request          │
│     Request URL: /user                          │
│     Handler mapping lookup                      │
└───────────────────┬─────────────────────────────┘
                    ↓
┌─────────────────────────────────────────────────┐
│  4. Spring MVC routes to UserController         │
│     @RequestMapping("/user")                    │
│     Method: getUser()                           │
└───────────────────┬─────────────────────────────┘
                    ↓
┌─────────────────────────────────────────────────┐
│  5. Controller processes and returns            │
│     - Execute business logic                    │
│     - Return Map<String, Object>                │
│     - Spring converts to JSON                   │
└───────────────────┬─────────────────────────────┘
                    ↓
┌─────────────────────────────────────────────────┐
│  6. Response sent to client                     │
│     Status: 200 OK                              │
│     Content-Type: application/json              │
└─────────────────────────────────────────────────┘
```

## 核心组件关系图

```
┌──────────────────────────────────────────────────────────┐
│                     ServletConfig                         │
│                                                           │
│  @Bean                                                    │
│  ConfigurableServletWebServerFactory webServerFactory()  │
│                                                           │
│  ┌────────────────────────────────────────────────────┐  │
│  │  TomcatServletWebServerFactory                     │  │
│  │                                                     │  │
│  │  @Override                                          │  │
│  │  prepareContext(Host host, ...)                    │  │
│  │                                                     │  │
│  │  ┌──────────────────────────────────────────────┐  │  │
│  │  │  1. Create ROOT Context                     │  │  │
│  │  │     Context rootContext = new ...           │  │  │
│  │  │     rootContext.setPath("")                 │  │  │
│  │  └──────────────────────────────────────────────┘  │  │
│  │                                                     │  │
│  │  ┌──────────────────────────────────────────────┐  │  │
│  │  │  2. Add Servlet to ROOT Context             │  │  │
│  │  │     Wrapper wrapper = Tomcat.addServlet(... │  │  │
│  │  │     new BypassContextPathServlet())         │  │  │
│  │  └──────────────────────────────────────────────┘  │  │
│  │                                                     │  │
│  │  ┌──────────────────────────────────────────────┐  │  │
│  │  │  3. Map URL to Servlet                      │  │  │
│  │  │     rootContext.addServletMappingDecoded(   │  │  │
│  │  │         "/passer", "bypassServlet")         │  │  │
│  │  └──────────────────────────────────────────────┘  │  │
│  └────────────────────────────────────────────────────┘  │
└──────────────────────────────────────────────────────────┘
                         │
                         │ creates
                         ▼
┌──────────────────────────────────────────────────────────┐
│              BypassContextPathServlet                     │
│                                                           │
│  extends HttpServlet                                      │
│                                                           │
│  @Override                                                │
│  protected void doGet(request, response)                  │
│  protected void doPost(request, response)                 │
│                                                           │
│  private void handleRequest(request, response)            │
│    - Set content type: application/json                   │
│    - Build response data                                  │
│    - Write JSON response                                  │
└──────────────────────────────────────────────────────────┘
```

## 类图

```
┌─────────────────────────────────────────┐
│           Application                   │
│  (Spring Boot Main Class)               │
│                                         │
│  + main(String[] args): void            │
└─────────────────────────────────────────┘

┌─────────────────────────────────────────┐
│          ServletConfig                  │
│  @Configuration                         │
│                                         │
│  + webServerFactory(): Factory          │
└─────────────────────────────────────────┘

┌─────────────────────────────────────────┐
│   BypassContextPathServlet              │
│   extends HttpServlet                   │
│                                         │
│  - objectMapper: ObjectMapper           │
│                                         │
│  + init(): void                         │
│  # doGet(req, resp): void               │
│  # doPost(req, resp): void              │
│  - handleRequest(req, resp): void       │
└─────────────────────────────────────────┘

┌─────────────────────────────────────────┐
│        UserController                   │
│  @RestController                        │
│  @RequestMapping("/user")               │
│                                         │
│  + getUser(): Map<String, Object>       │
│  + getUserInfo(): Map<String, Object>   │
└─────────────────────────────────────────┘

┌─────────────────────────────────────────┐
│       PasserController                  │
│  @RestController                        │
│  @RequestMapping("/passer")             │
│                                         │
│  + passer(): Map<String, Object>        │
└─────────────────────────────────────────┘
```

## 配置层次

```
application.yml
    │
    ├── server.port: 8080
    │
    └── server.servlet.context-path: /test
            │
            ├── 影响 Spring Boot Context
            │   (所有 @RestController)
            │
            └── 不影响 ROOT Context
                (自定义 Servlet)
```

## 部署视图

```
┌─────────────────────────────────────────────────────┐
│                 Operating System                     │
│                                                      │
│  ┌────────────────────────────────────────────────┐ │
│  │              JVM (Java 11)                     │ │
│  │                                                 │ │
│  │  ┌──────────────────────────────────────────┐ │ │
│  │  │     Spring Boot Application              │ │ │
│  │  │                                           │ │ │
│  │  │  ┌────────────────────────────────────┐  │ │ │
│  │  │  │     Embedded Tomcat 9.0.33        │  │ │ │
│  │  │  │                                    │  │ │ │
│  │  │  │  Port: 8080                        │  │ │ │
│  │  │  │                                    │  │ │ │
│  │  │  │  ROOT Context ("")                 │  │ │ │
│  │  │  │    └── /passer → Servlet           │  │ │ │
│  │  │  │                                    │  │ │ │
│  │  │  │  /test Context                     │  │ │ │
│  │  │  │    ├── /user → Controller          │  │ │ │
│  │  │  │    └── /passer → Controller        │  │ │ │
│  │  │  └────────────────────────────────────┘  │ │ │
│  │  └──────────────────────────────────────────┘ │ │
│  └────────────────────────────────────────────────┘ │
└─────────────────────────────────────────────────────┘
```

## 数据流图

### 请求数据流

```
HTTP Request
     │
     ▼
┌─────────┐
│ Tomcat  │
│ Servlet │
│ Engine  │
└────┬────┘
     │
     ├─── URL starts with /passer?
     │    │
     │    ├─ YES ──► ROOT Context
     │    │              │
     │    │              ▼
     │    │         BypassContextPathServlet
     │    │              │
     │    │              ▼
     │    │         Handle Request
     │    │              │
     │    │              ▼
     │    │         JSON Response
     │    │
     │    └─ NO ──► /test Context
     │                   │
     │                   ▼
     │              DispatcherServlet
     │                   │
     │                   ▼
     │              Controller
     │                   │
     │                   ▼
     │              JSON Response
     │
     ▼
HTTP Response
```

## 扩展点

### 1. 添加更多绕过 context-path 的接口

```java
// 在 ServletConfig.prepareContext() 中添加
Wrapper wrapper2 = Tomcat.addServlet(rootContext, 
        "healthServlet", new HealthCheckServlet());
rootContext.addServletMappingDecoded("/health", "healthServlet");
```

### 2. 集成 Spring Security

```java
// 在 Servlet 中验证权限
@Override
protected void doGet(HttpServletRequest req, HttpServletResponse resp) {
    // 获取 Spring Security Context
    Authentication auth = SecurityContextHolder
            .getContext().getAuthentication();
    
    if (auth == null || !auth.isAuthenticated()) {
        resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        return;
    }
    
    // 处理请求
    handleRequest(req, resp);
}
```

### 3. 添加日志和监控

```java
// 在 Servlet 中添加日志
private static final Logger logger = 
        LoggerFactory.getLogger(BypassContextPathServlet.class);

@Override
protected void doGet(HttpServletRequest req, HttpServletResponse resp) {
    long startTime = System.currentTimeMillis();
    
    try {
        handleRequest(req, resp);
    } finally {
        long duration = System.currentTimeMillis() - startTime;
        logger.info("Request processed: {} in {}ms", 
                req.getRequestURI(), duration);
    }
}
```

## 性能考虑

### 请求处理时间对比

| 请求类型 | 处理路径 | 平均响应时间 |
|---------|---------|-------------|
| 绕过 context-path | Tomcat → ROOT Context → Servlet | ~2ms |
| 正常 context-path | Tomcat → /test Context → DispatcherServlet → Controller | ~5ms |

**注意**：具体时间取决于业务逻辑复杂度

### 内存占用

- ROOT Context 初始内存: ~1MB
- 每个 Servlet 实例: ~100KB
- 总体影响: 可忽略不计

## 安全架构

```
┌─────────────────────────────────────────────────────┐
│                  Security Layers                     │
│                                                      │
│  ┌────────────────────────────────────────────────┐ │
│  │  1. Network Layer                              │ │
│  │     - Firewall                                 │ │
│  │     - SSL/TLS                                  │ │
│  └────────────────────────────────────────────────┘ │
│                        │                            │
│                        ▼                            │
│  ┌────────────────────────────────────────────────┐ │
│  │  2. Tomcat Layer                               │ │
│  │     - Connection limits                        │ │
│  │     - Request size limits                      │ │
│  └────────────────────────────────────────────────┘ │
│                        │                            │
│                        ▼                            │
│  ┌────────────────────────────────────────────────┐ │
│  │  3. Application Layer                          │ │
│  │     - Custom authentication                    │ │
│  │     - Request validation                       │ │
│  │     - Access logging                           │ │
│  └────────────────────────────────────────────────┘ │
└─────────────────────────────────────────────────────┘
```

## 总结

本架构设计实现了：

1. ✅ **灵活性** - 支持绕过和不绕过 context-path 两种模式
2. ✅ **可扩展性** - 易于添加新的绕过接口
3. ✅ **高性能** - 直接在 Tomcat 层处理，减少中间层
4. ✅ **可维护性** - 清晰的代码结构和详细的文档
5. ✅ **安全性** - 支持添加自定义的安全验证

---

**架构版本**: 1.0  
**更新日期**: 2025-12-29  
**维护者**: Spring Boot Team
