# 📚 项目文档导航

## 🎯 项目概述

这是一个 Spring Boot 2.2.6 示例项目，展示了**如何绕过 `server.servlet.context-path` 配置**，使特定接口可以直接通过根路径访问，同时保持其他接口仍然需要 context-path 前缀。

## 📖 文档列表

### 1️⃣ 快速开始

- **[QUICKSTART.md](QUICKSTART.md)** 📘
  - 适合人群：初学者、急需解决问题的开发者
  - 内容：环境配置、快速启动、接口测试、常见问题
  - 阅读时间：10 分钟
  - **推荐首先阅读**

### 2️⃣ 详细说明

- **[README.md](README.md)** 📗
  - 适合人群：需要深入了解的开发者
  - 内容：问题描述、解决方案详解、项目结构、技术栈
  - 阅读时间：20 分钟
  - 推荐在快速开始后阅读

### 3️⃣ 架构设计

- **[ARCHITECTURE.md](ARCHITECTURE.md)** 📙
  - 适合人群：架构师、技术负责人
  - 内容：系统架构图、请求流程、类图、部署视图
  - 阅读时间：15 分钟
  - 推荐用于技术评审和设计参考

### 4️⃣ 项目总结

- **[PROJECT_SUMMARY.md](PROJECT_SUMMARY.md)** 📕
  - 适合人群：项目经理、技术总监
  - 内容：完成情况、技术亮点、应用价值、学习收获
  - 阅读时间：15 分钟
  - 推荐用于项目汇报

## 🔧 测试脚本

### Windows 用户

```powershell
.\test-api.ps1
```

**文件**: [test-api.ps1](test-api.ps1)

### Linux/Mac 用户

```bash
chmod +x test-api.sh
./test-api.sh
```

**文件**: [test-api.sh](test-api.sh)

## 📂 代码导航

### 核心代码

```
src/main/java/com/example/demo/
├── Application.java                          # ⭐ Spring Boot 主启动类
│
├── config/
│   ├── ServletConfig.java                   # ⭐⭐⭐ 核心配置（绕过 context-path）
│   └── FilterConfig.java                    # 备选方案（未启用）
│
├── controller/
│   ├── UserController.java                  # 普通 Controller 示例
│   └── PasserController.java                # 可绕过的 Controller 示例
│
├── servlet/
│   └── BypassContextPathServlet.java        # ⭐⭐ 自定义 Servlet（绕过实现）
│
└── filter/
    └── BypassContextPathFilter.java         # 备选 Filter 实现
```

**重要程度说明:**
- ⭐⭐⭐ 必须理解：核心实现逻辑
- ⭐⭐ 重要：关键业务代码
- ⭐ 参考：辅助和示例代码

### 配置文件

```
src/main/resources/
└── application.yml                          # ⭐ 应用配置（包含 context-path）
```

## 🚀 快速命令

### 编译项目

```bash
mvn clean package
```

### 启动应用

```bash
mvn spring-boot:run
```

或者：

```bash
java -jar target/springboot-contextpath-demo-1.0.0-SNAPSHOT.jar
```

### 测试接口

```bash
# 测试绕过 context-path
curl http://localhost:8080/passer

# 测试正常访问
curl http://localhost:8080/test/user

# 测试双重访问
curl http://localhost:8080/test/passer
```

## 📊 学习路径

### 路径 1: 快速上手（推荐新手）

```
1. 阅读 QUICKSTART.md
   ↓
2. 启动项目
   ↓
3. 测试接口
   ↓
4. 查看核心代码：ServletConfig.java
   ↓
5. 查看 Servlet 实现：BypassContextPathServlet.java
```

**预计学习时间**: 1 小时

### 路径 2: 深入学习（推荐有经验开发者）

```
1. 阅读 README.md
   ↓
2. 阅读 ARCHITECTURE.md
   ↓
3. 研究核心代码实现
   ↓
4. 对比两种方案（Servlet vs Filter）
   ↓
5. 尝试扩展功能
```

**预计学习时间**: 3-4 小时

### 路径 3: 技术评审（推荐架构师）

```
1. 阅读 PROJECT_SUMMARY.md
   ↓
2. 阅读 ARCHITECTURE.md
   ↓
3. 查看核心代码设计
   ↓
4. 评估方案的优缺点
   ↓
5. 考虑实际应用场景
```

**预计学习时间**: 2 小时

## 🎓 知识点索引

### Spring Boot 相关

- ✅ 自定义 Servlet 容器配置
- ✅ `TomcatServletWebServerFactory` 使用
- ✅ `ServletRegistrationBean` 原理
- ✅ Embedded Tomcat 配置
- ✅ Context Path 机制

### Tomcat 相关

- ✅ Tomcat 架构（Host、Context、Wrapper）
- ✅ ROOT Context 创建
- ✅ Servlet 注册和映射
- ✅ 多 Context 配置
- ✅ Servlet 生命周期

### Java Servlet 相关

- ✅ HttpServlet 开发
- ✅ Servlet 请求处理
- ✅ JSON 响应生成
- ✅ Spring Bean 注入（在 Servlet 中）
- ✅ WebApplicationContext 使用

### 设计模式

- ✅ 工厂模式（ServletWebServerFactory）
- ✅ 模板方法模式（prepareContext）
- ✅ 责任链模式（Filter Chain）
- ✅ 代理模式（ServletRequestWrapper）

## 🔍 问题排查

### 常见问题快速链接

| 问题 | 解决方案 | 文档位置 |
|------|---------|----------|
| 如何添加更多绕过接口？ | 查看扩展使用 | [README.md § 扩展使用](README.md#扩展使用) |
| 如何在 Servlet 中使用 Spring Bean？ | 查看常见问题 | [QUICKSTART.md § Q2](QUICKSTART.md#q2-如何在自定义-servlet-中使用-spring-bean) |
| 如何切换到 Filter 方案？ | 查看方案二说明 | [README.md § 方案二](README.md#方案二filter-转发推荐需手动启用) |
| 性能影响如何？ | 查看性能分析 | [ARCHITECTURE.md § 性能考虑](ARCHITECTURE.md#性能考虑) |
| 有安全风险吗？ | 查看安全建议 | [PROJECT_SUMMARY.md § 安全建议](PROJECT_SUMMARY.md#安全建议) |

### 调试建议

1. **查看日志**
   ```bash
   # 查看应用日志
   tail -f logs/spring-boot-application.log
   ```

2. **检查端口**
   ```bash
   # Windows
   netstat -ano | findstr :8080
   
   # Linux/Mac
   lsof -i :8080
   ```

3. **验证 Context**
   - 启动日志应显示：`Tomcat started on port(s): 8080 (http) with context path '/test'`
   - 访问 `/passer` 应该返回 200
   - 访问 `/test/user` 应该返回 200

## 💡 实际应用场景

### 1. 第三方回调接口

```java
// 某些第三方系统（如支付、消息推送）的回调地址不支持 context-path
// 例如：http://yourdomain.com/callback
// 而不是：http://yourdomain.com/app/callback
```

**文档参考**: [PROJECT_SUMMARY.md § 实际应用价值](PROJECT_SUMMARY.md#实际应用价值)

### 2. 健康检查接口

```java
// 监控系统通常期望固定的健康检查路径
// 例如：http://yourdomain.com/health
```

**文档参考**: [QUICKSTART.md § 实际应用场景](QUICKSTART.md#实际应用场景)

### 3. 向后兼容

```java
// 系统升级添加了 context-path，但需要保持旧 API 可访问
// 旧 API：http://yourdomain.com/api/v1/...
// 新 API：http://yourdomain.com/app/api/v1/...
```

**文档参考**: [README.md § 使用建议](README.md#使用建议)

## 🎯 下一步建议

### 对于学习者

1. ✅ 完成快速开始部分
2. ✅ 理解核心代码逻辑
3. ✅ 尝试修改代码并测试
4. ✅ 尝试添加新的绕过接口
5. ✅ 研究 Filter 方案的实现

### 对于实际项目使用者

1. ✅ 评估是否真的需要绕过 context-path
2. ✅ 选择合适的方案（Servlet vs Filter）
3. ✅ 添加必要的安全验证
4. ✅ 实施日志和监控
5. ✅ 编写单元测试

### 对于贡献者

1. ✅ Fork 项目
2. ✅ 添加新功能或改进
3. ✅ 补充文档
4. ✅ 提交 Pull Request

## 📝 版本历史

| 版本 | 日期 | 说明 |
|------|------|------|
| 1.0.0 | 2025-12-29 | 初始版本发布 |
|  |  | - 实现了 Servlet 方案 |
|  |  | - 提供了 Filter 备选方案 |
|  |  | - 完整的文档体系 |

## 📧 反馈和支持

如果您有任何问题或建议，请：

1. 查看相关文档
2. 搜索常见问题
3. 提交 Issue（如果是公开项目）
4. 联系项目维护者

## 📜 许可证

本项目采用 MIT 许可证，详见 [LICENSE](LICENSE) 文件。

---

## 🌟 推荐阅读顺序

### 第一次阅读（30 分钟）

1. 📘 [QUICKSTART.md](QUICKSTART.md) - 10 分钟
2. 🚀 启动项目并测试 - 10 分钟
3. 👀 浏览核心代码 - 10 分钟

### 深入学习（2 小时）

1. 📗 [README.md](README.md) - 20 分钟
2. 📙 [ARCHITECTURE.md](ARCHITECTURE.md) - 15 分钟
3. 💻 研究核心代码实现 - 45 分钟
4. 🎯 尝试扩展功能 - 40 分钟

### 项目总结（30 分钟）

1. 📕 [PROJECT_SUMMARY.md](PROJECT_SUMMARY.md) - 15 分钟
2. 📊 对比不同方案 - 10 分钟
3. 🤔 思考实际应用 - 5 分钟

---

**项目地址**: `d:\Professional\myCode\cursor\Springboot`  
**创建日期**: 2025-12-29  
**文档版本**: 1.0  
**状态**: ✅ 完成并可用

**Happy Coding! 🚀**
