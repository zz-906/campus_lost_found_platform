# 校园失物招领平台 - 系统架构文档

这是一个基于 Spring Boot 的校园失物招领平台的系统架构分析。

## 1. 项目结构概览

本项目采用经典的分层架构，遵循 MVC (Model-View-Controller) 设计模式，并扩展了服务层和数据访问层，以实现关注点分离，提高代码的可维护性和可扩展性。

```
com/campuslostfoundplatform/
├── CampusLostFoundPlatformApplication.java  # Spring Boot 主启动类
├── config/                                  # 配置类目录
│   ├── SecurityConfig.java                  # Spring Security 安全配置
│   └── WebConfig.java                       # Web 相关配置 (如 CORS)
├── controller/                              # 控制器层 (API 入口)
│   ├── LostItemController.java
│   └── ...
├── dto/                                     # 数据传输对象 (Data Transfer Objects)
│   ├── LostItemDto.java
│   └── ...
├── entity/                                  # 数据库实体类 (JPA Entities)
│   ├── LostItem.java
│   └── ...
├── repository/                              # 数据仓库层 (Data Access Layer)
│   ├── LostItemRepository.java
│   └── ...
├── security/                                # 安全相关实现
│   ├── JwtTokenProvider.java                # JWT 生成与验证
│   └── JwtAuthenticationFilter.java         # JWT 认证过滤器
└── service/                                 # 服务层 (核心业务逻辑)
    ├── LostItemService.java
    └── ...
```

## 2. 各层职责详解

*   **`entity/` (实体层)**: 定义了与数据库表映射的 Java 对象（POJO）。它们是应用的核心数据模型。
*   **`repository/` (数据仓库层)**: 接口层，继承自 Spring Data JPA。负责封装对数据库的 CRUD 操作，将数据访问的实现细节与业务逻辑分离。
*   **`service/` (服务层)**: 包含应用的核心业务逻辑。它被控制器调用，协调 `repository` 层来完成特定的业务功能，如用户注册、发布失物信息、物品匹配等。
*   **`dto/` (数据传输对象层)**: 用于在各层之间，特别是 `controller` 和 `service` 层之间传递数据。使用 DTO 可以避免直接暴露数据库实体，并能根据前端需求定制数据结构。
*   **`controller/` (控制器层)**: 作为应用的 API 入口，负责接收客户端（如浏览器）的 HTTP 请求，解析请求参数，调用相应的 `service` 层方法处理业务，并最终将结果（通常是 JSON 格式）返回给客户端。
*   **`security/` (安全层)**: 基于 Spring Security 实现，负责处理用户的认证（你是谁？）和授权（你能做什么？）。本项目使用 JWT (JSON Web Tokens) 进行无状态认证。
*   **`config/` (配置层)**: 存放应用的配置类。例如，`SecurityConfig` 用来定义安全规则（如哪些 URL 需要登录访问），`WebConfig` 用来配置跨域等。

## 3. 系统数据流与架构图

下图展示了用户请求在系统中的典型处理流程：

```mermaid
graph TD
    subgraph "客户端 (Browser/Mobile)"
        A[用户界面]
    end

    subgraph "后端服务器 (Spring Boot)"
        B(Controller Layer) -- 调用 --> C(Service Layer)
        C -- 调用 --> D(Repository Layer)
        D -- 操作 --> E[数据库 (Database)]
        B -- 使用 --> F(DTOs)
        C -- 使用 --> F
        D -- 操作 --> G(Entities)
        C -- 使用 --> G
        H(Security) -- 保护 --> B
    end

    A -- 1. 发送 HTTP 请求 --> B
    B -- 2. 调用服务处理 --> C
    C -- 3. 通过仓库访问数据 --> D
    D -- 4. 与数据库交互 --> E
    B -- 5. 返回 JSON 响应 --> A
```

**流程说明:**

1.  **用户请求**: 用户通过客户端界面发起一个操作，例如“发布失物信息”。
2.  **控制器接收**: `Controller` 层的对应端点接收到该 HTTP 请求。
3.  **安全验证**: `Security` 层的过滤器会拦截请求，验证 JWT 的有效性，确保用户已登录并有权限执行该操作。
4.  **服务处理**: `Controller` 将请求数据（通常封装在 `DTO` 中）传递给 `Service` 层进行业务逻辑处理。
5.  **数据访问**: `Service` 层调用 `Repository` 层的方法来持久化或查询数据。
6.  **响应返回**: `Controller` 将 `Service` 层的处理结果（同样可能封装在 `DTO` 中）序列化为 JSON 格式，并通过 HTTP 响应返回给客户端。
7.  **界面更新**: 客户端收到响应后，更新用户界面。
