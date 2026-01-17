

# Reggie 外卖点餐系统 (Reggie Take-Out System)

## 项目简介

Reggie 是一个功能完整的**外卖点餐系统**实战项目，采用目前主流的技术栈实现。该项目包含**后台管理系统**（面向商家管理员）和**移动端小程序/H5**（面向消费者）两大部分，旨在提供从菜品管理、用户下单到订单履约的全流程解决方案。

## 技术栈

### 后端技术
*   **核心框架**: Spring Boot
*   **ORM 框架**: MyBatis-Plus (简化数据库操作，自动填充字段)
*   **数据库**: MySQL
*   **缓存**: Redis (用于短信验证码、套餐数据缓存等)
*   **安全**: Lombok, Filter (登录拦截)

### 前端技术
*   **后台管理 (PC端)**: Vue.js 2.x, Element-UI
*   **用户端 (移动端)**: Vue.js (Mobile), Vant UI (移动端组件库)

## 核心功能模块

### 后台管理 (Admin)
*   **员工管理**: 员工账号的登录、状态控制、信息维护。
*   **分类管理**: 菜品分类（如：热销、主食、饮料）和套餐分类的管理。
*   **菜品管理**: 包含菜品的图片上传、信息编辑、口味配置、启停售状态。
*   **套餐管理**: 菜品的组合打包销售，支持关联具体菜品。
*   **订单管理**: 查看、取消、派送订单，统计订单数据。
*   **公共模块**: 文件上传与下载（图片处理）。

### 用户端 (Client)
*   **用户登录**: 基于手机号和短信验证码的登录方式。
*   **点餐浏览**: 按分类查看菜单，加入购物车，选择菜品口味。
*   **购物车**: 实时计算价格，修改数量，清空购物车。
*   **下单支付**: 选择收货地址，提交订单。
*   **个人中心**: 查看历史订单，地址管理。

## 项目结构

```text
src/main/java/com/zrrd/reggie
├── common                  # 公共组件
│   ├── R.java             # 统一响应结果封装
│   ├── ThreadLocalUtil.java # 线程本地变量工具(存储当前登录ID)
│   └── ValidateCodeUtils.java # 验证码生成工具
├── config                  # 配置类
│   ├── MyMetaObjecthandler.java # MyBatis-Plus 自动填充处理器
│   ├── MybarisPlusConfig.java   # MyBatis-Plus 配置(分页插件等)
│   └── WebMvcConfig.java   # Web MVC 配置(静态资源映射)
├── bean                    # 实体类与数据传输对象(DTO)
│   ├── Category.java       # 分类
│   ├── Dish.java           # 菜品
│   ├── DishDto.java        # 菜品数据传输对象(含口味)
│   ├── Orders.java         # 订单
│   ├── Setmeal.java        # 套餐
│   └── User.java           # 用户
├── controller              # 控制器(API接口)
│   ├── EmployeeController.java
│   ├── DishController.java
│   ├── OrderController.java
│   ├── SetmealController.java
│   └── UserController.java
├── filter                  # 过滤器
│   └── LoginCheckFilter.java # 登录拦截器
├── mapper                  # Mapper接口
└── service                 # 业务逻辑层
    └── impl                # 业务实现类
```

## 快速开始

### 环境要求
*   JDK 1.8+
*   MySQL 5.7+ (建议8.0)
*   Redis 3.0+
*   Maven 3.6+

### 数据库配置
1.  创建数据库 `reggie`。
2.  执行 SQL 脚本（通常位于项目目录或相关文档中）初始化表结构和基础数据。

### 后端运行
1.  修改 `src/main/resources/application.yml` 中的数据库连接信息 (`url`, `username`, `password`) 和 Redis 连接信息。
2.  确保 Redis 服务已启动。
3.  运行 `ReggieApplication.java` 中的 `main` 方法启动 Spring Boot 服务。
    *   默认端口: 8080

### 前端部署
*   **后台管理**: 使用 Vue CLI 构建，部署到 Nginx 或其他 Web 服务器。
*   **用户端**: 移动端 H5 页面，构建后同样部署至 Web 服务器或直接访问静态页面。

## API 概览 (部分)

*   `POST /employee/login`: 员工登录
*   `GET /dish/page`: 分页查询菜品
*   `POST /order/submit`: 提交订单
*   `GET /user/sendMsg`: 发送短信验证码
*   `GET /setmeal/list`: 根据分类ID查询套餐

## 许可证

本项目仅供学习交流使用。