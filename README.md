# Talis 智能学习辅助系统 - Web 管理后端

##  项目简介

Talis 智能学习辅助系统的 Web 管理后端，基于 Spring Boot 构建的企业级教育管理平台。提供员工管理、学员管理、班级管理、课程管理、部门管理等核心功能，支持数据统计与分析。

## 🚀 技术栈

### 核心框架
- **Spring Boot 4.0.3** - 主框架
- **Java 17** - 开发语言
- **MyBatis 4.0.1** - ORM 框架

### 数据存储
- **MySQL** - 关系型数据库
- **Redis** - 缓存数据库
- **Redisson 3.13.6** - Redis 客户端（分布式锁）

### 消息队列
- **RabbitMQ** - 异步消息处理

### 安全认证
- **JWT (jjwt 0.9.1)** - Token 认证
- **Spring AOP** - 操作日志记录

### 文件存储
- **阿里云 OSS** - 对象存储服务

### 工具库
- **Lombok** - 简化代码
- **Hutool 5.8.25** - Java 工具类库
- **Fastjson 2.0.40** - JSON 处理
- **PageHelper 1.4.7** - 分页插件
- **Jackson** - 时间序列化处理

### 测试
- **JUnit 5.11.4** - 单元测试
- **Spring Boot Test** - 集成测试

## 📁 项目结构

tlias-web-management/
├── src/main/java/com/dhc/
│   ├── anno/              # 自定义注解
│   ├── aop/               # AOP 切面（操作日志）
│   ├── config/            # 配置类
│   ├── consumer/          # RabbitMQ 消费者
│   ├── controller/        # 控制器层（15个）
│   ├── exception/         # 异常处理
│   ├── filter/            # 过滤器
│   ├── interceptor/       # 拦截器
│   ├── mapper/            # MyBatis Mapper
│   ├── pojo/              # 实体类
│   ├── service/           # 业务逻辑层
│   ├── task/              # 定时任务
│   └── utils/             # 工具类
├── src/main/resources/    # 配置文件
└── pom.xml                # Maven 配置

## ✨ 核心功能

- 👥 **员工管理** - 员工信息维护与统计
- 🎓 **学员管理** - 学员信息管理与分析
- 📚 **班级管理** - 班级创建、学员分配
- 📖 **课程管理** - 课程设置与管理
- 🏢 **部门管理** - 组织架构管理
- 📊 **数据统计** - 多维度数据分析
- 🔐 **用户认证** - JWT Token 登录验证
- 📝 **操作日志** - AOP 自动记录操作日志
- ☁️ **文件上传** - 阿里云 OSS 存储
- 🔒 **分布式锁** - Redisson 实现并发控制
- 📨 **异步处理** - RabbitMQ 消息队列

## 🛠️ 环境要求

- JDK 17+
- Maven 3.6+
- MySQL 5.7+ / 8.0+
- Redis 5.0+
- RabbitMQ 3.8+

## 📦 快速开始

### 1. 克隆项目

git clone https://github.com/你的用户名/tlias-web-management.git
cd tlias-web-management

### 2. 配置数据库

在 src/main/resources/application.yml 中配置：

spring:
  datasource:
    url: jdbc:mysql://localhost:3306/your_database
    username: your_username
    password: your_password
  
  data:
    redis:
      host: localhost
      port: 6379
  
  rabbitmq:
    host: localhost
    port: 5672
    username: guest
    password: guest

### 3. 配置阿里云 OSS（可选）

aliyun:
  oss:
    endpoint: your-endpoint
    access-key-id: your-access-key-id
    access-key-secret: your-access-key-secret
    bucket-name: your-bucket-name

### 4. 编译运行

# 编译项目
mvn clean package

# 运行项目
mvn spring-boot:run

# 或直接运行 JAR
java -jar target/talis-web-management-0.0.1-SNAPSHOT.jar

### 5. 访问应用

默认端口：8080  
访问地址：http://localhost:8080

## 🔧 开发说明

### 操作日志

使用 @OperateLog 注解自动记录操作：

@OperateLog(module = "员工管理", operation = "添加员工")
@PostMapping("/employees")
public Result addEmployee(@RequestBody Employee employee) {
    // ...
}

### 分布式锁

使用 Redisson 实现：

RLock lock = redissonClient.getLock("lock:key");
lock.lock();
try {
    // 业务逻辑
} finally {
    lock.unlock();
}

### 异步消息

通过 RabbitMQ 发送消息：

rabbitTemplate.convertAndSend("exchange", "routingKey", message);

## 📄 API 文档

启动项目后访问 Swagger UI（如果已配置）：  
http://localhost:8080/swagger-ui.html

## 🤝 贡献指南

1. Fork 本仓库
2. 创建特性分支 (git checkout -b feature/AmazingFeature)
3. 提交更改 (git commit -m 'Add some AmazingFeature')
4. 推送到分支 (git push origin feature/AmazingFeature)
5. 开启 Pull Request

## 📝 许可证

本项目采用 MIT 许可证

## 👨‍💻 作者

- **DHC** - [GitHub](https://github.com/你的用户名)

## 🙏 致谢

感谢以下开源项目：
- Spring Boot
- MyBatis
- Redis
- RabbitMQ
- Alibaba Cloud OSS

---

⭐ 如果这个项目对你有帮助，请给个 Star！
