# 摄影棚预约小程序

## 项目简介
摄影棚预约小程序后端服务，基于 Spring Boot 3 + MyBatis-Plus 开发。

## 技术栈
- Java 21
- Spring Boot 3.2
- MyBatis-Plus 3.5
- MySQL 8.0
- Redis 7.x
- JWT

## 快速开始

### 1. 初始化数据库
```bash
mysql -u root -p < sql/init.sql
```

### 2. 配置
修改 `src/main/resources/application.yml` 中的数据库连接信息

### 3. 启动
```bash
cd server
mvn spring-boot:run
```

### 4. 访问
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **Knife4j**: http://localhost:8080/doc.html
- **API JSON**: http://localhost:8080/v3/api-docs

## 接口文档

### 认证
| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/v1/auth/login | 登录 |
| POST | /api/v1/auth/register | 注册 |
| POST | /api/v1/auth/send-code | 发送验证码 |

### 场景
| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/v1/studios | 场景列表 |
| GET | /api/v1/studios/{id} | 场景详情 |

### 预约
| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/v1/bookings | 创建预约 |
| GET | /api/v1/bookings | 我的预约 |
| PUT | /api/v1/bookings/{id}/cancel | 取消预约 |

## 默认账号
- 手机号: 13800000000
- 密码: admin123

## 开发规范
- 遵循阿里巴巴Java开发规范
- 使用Lombok简化代码
- 所有接口返回统一Result格式
- 使用Swagger生成API文档
