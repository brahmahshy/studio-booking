# 摄影棚预约小程序 - 后端服务

## 📦 项目简介

基于 Java 21 + Spring Boot 3 + MyBatis-Plus 的摄影棚预约小程序后端服务。

## 🛠️ 技术栈

| 技术 | 版本 |
|------|------|
| Java | 21 |
| Spring Boot | 3.2.5 |
| MyBatis-Plus | 3.5.6 |
| MySQL | 8.0 |
| Redis | 7.x |
| JWT | 0.12.5 |

## 🚀 快速开始

### 环境要求

- JDK 21+
- MySQL 8.0+
- Redis 7.x
- Maven 3.8+

### 配置步骤

#### 1. 创建数据库

```bash
mysql -u root -p < sql/init.sql
```

#### 2. 修改配置文件

编辑 `src/main/resources/application.yml`，配置数据库和Redis连接：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/studio_booking
    username: your_username
    password: your_password

  data:
    redis:
      host: localhost
      port: 6379
```

#### 3. 编译运行

```bash
# 编译
mvn clean package -DskipTests

# 运行
java -jar target/studio-booking-1.0.0.jar

# 或开发模式运行
mvn spring-boot:run
```

#### 4. 访问服务

- API地址: http://localhost:8080
- Swagger文档: http://localhost:8080/swagger-ui.html

## 📚 API接口

### 认证接口

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/v1/auth/login | 账号密码登录 |
| POST | /api/v1/auth/register | 注册 |
| POST | /api/v1/auth/wechat-login | 微信登录 |
| POST | /api/v1/auth/refresh | 刷新Token |
| POST | /api/v1/auth/send-code | 发送验证码 |

### 用户接口

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/v1/users/me | 获取当前用户信息 |
| PUT | /api/v1/users/me | 更新用户信息 |

### 场景接口

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/v1/studios | 获取场景列表 |
| GET | /api/v1/studios/{id} | 获取场景详情 |
| POST | /api/v1/studios | 创建场景(管理) |
| PUT | /api/v1/studios/{id} | 更新场景(管理) |
| DELETE | /api/v1/studios/{id} | 删除场景(管理) |

### 预约接口

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/v1/bookings/available | 获取可预约时段 |
| POST | /api/v1/bookings | 创建预约 |
| GET | /api/v1/bookings/my | 我的预约列表 |
| GET | /api/v1/bookings/{id} | 预约详情 |
| PUT | /api/v1/bookings/{id}/cancel | 取消预约 |

### 管理端接口

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/v1/admin/bookings | 预约列表 |
| PUT | /api/v1/admin/bookings/{id}/approve | 审核通过 |
| PUT | /api/v1/admin/bookings/{id}/reject | 审核拒绝 |
| GET | /api/v1/admin/studios | 场景列表 |
| POST | /api/v1/admin/studios | 创建场景 |
| PUT | /api/v1/admin/studios/{id} | 更新场景 |
| DELETE | /api/v1/admin/studios/{id} | 删除场景 |

## 🔐 默认账号

| 角色 | 手机号 | 密码 |
|------|--------|------|
| 管理员 | 13800000000 | admin123 |

## 📁 项目结构

```
server/
├── src/main/java/com/studio/booking/
│   ├── common/           # 公共模块
│   │   ├── annotation/   # 自定义注解
│   │   ├── config/       # 配置类
│   │   ├── constant/    # 常量
│   │   ├── exception/   # 异常处理
│   │   ├── interceptor/ # 拦截器
│   │   ├── result/      # 统一返回
│   │   └── utils/        # 工具类
│   ├── controller/       # 控制器
│   │   └── admin/        # 管理端
│   ├── dto/              # 数据传输对象
│   ├── entity/           # 实体类
│   ├── mapper/           # 数据访问层
│   ├── service/          # 业务逻辑
│   │   └── impl/         # 实现类
│   └── enums/            # 枚举
├── src/main/resources/
│   ├── mapper/           # MyBatis XML
│   └── application.yml   # 配置文件
├── sql/                  # SQL脚本
└── pom.xml               # Maven配置
```

## 🔒 安全特性

- JWT Token 认证
- 密码 Bcrypt 加密存储
- 接口限流（基于Redis）
- SQL注入防护（MyBatis-Plus参数化查询）
- XSS防护
- CORS跨域配置

## 📝 开发规范

1. **命名规范**
   - 类名：大驼峰命名（如 `UserController`）
   - 方法名：小驼峰命名（如 `getUserInfo`）
   - 变量名：小驼峰命名

2. **代码风格**
   - 使用 Lombok 简化代码
   - 使用 Stream API 处理集合
   - 遵循阿里巴巴Java开发规范

3. **提交规范**
   - commit message 使用中文描述
   - 格式：`[模块] 描述`

## 📄 许可证

MIT License
