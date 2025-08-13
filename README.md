# 校园失物招领平台

欢迎使用校园失物招领平台！本平台旨在为校园师生提供一个集中、高效的失物招领服务，帮助用户找到遗失物品或登记拾到物品的信息。

## 功能介绍

- **失物拾物登记**: 用户可以登记拾到的物品信息，便于失主找到。
- **失物拾物查询**: 用户能够搜索遗失的物品，查看登记的信息和状态。
- **物品认领**: 失主可以认领自己的失物，方便快速找回。

## 系统架构

该项目是一个典型的基于Spring Boot的Web应用，主要技术栈如下：
		**后端框架:** 	Spring Boot
		**核心组件:**	Spring Web: 用于构建RESTful API。
		**Spring Security:**	 用于处理认证和授权。
		**Spring Data JPA / Hibernate:** 	用于数据持久化，与关系型数据库交互。
		**认证机制:**	 JSON Web Token (JWT)，实现了无状态认证。
		**数据库:** 	后端连接的是一个关系型数据库 MySQL
		**开发语言:** 	Java
		**辅助工具:**	Lombok: 通过注解自动生成getter, setter等样板代码，简化实体类和DTO的编写。
		**Maven:** 	Spring Boot项目标准的构建工具。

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

##  各层职责详解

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
        D -- 操作 --> E[(Database)]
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

## 系统使用

- **克隆项目**

  ```bash
  git clone [your-repository-url]
  cd campus-lost-found-platform
  ```
- **配置数据库**

  - 打开 `src/main/resources/application.properties` 文件。

  - 修改以下数据库连接信息以匹配您的环境：

    ```properties
    spring.datasource.url=jdbc:mysql://localhost:3306/your_database_name?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
    spring.datasource.username=your_username
    spring.datasource.password=your_password
    ```

- **配置JWT和邮箱**

  - 在 `application.properties` 中，设置您的JWT密钥和邮箱服务器信息：

    ```properties
    # JWT
    jwt.secret=your-very-long-and-secure-jwt-secret-key
    jwt.expiration=86400000 # 24 hours
    
    # Email
    spring.mail.host=smtp.example.com
    spring.mail.port=587
    spring.mail.username=your-email@example.com
    spring.mail.password=your-email-password
    spring.mail.properties.mail.smtp.auth=true
    spring.mail.properties.mail.smtp.starttls.enable=true
    ```

- **运行项目**

  ```bash
  mvn spring-boot:run
  ```

  项目将在 `http://localhost:8080` 启动。

## 联系我们

如有任何问题或建议，请联系我们：

- 邮箱: [zhez13135@gmail.com](mailto:2173990147@qq.com)

