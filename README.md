

# Reggie 外卖点餐系统

## 项目简介

Reggie 是一个功能完整的**外卖点餐系统**实战项目，采用目前主流的技术栈实现。该项目采用前后端分离架构，包含**后台管理系统**（面向商家管理员）和**移动端 H5/小程序**（面向消费者）两大部分，旨在提供从菜品管理、用户下单到订单履约的全流程解决方案。

项目涵盖了餐饮系统的核心业务逻辑，包括分类管理、菜品（含口味）管理、套餐管理、购物车逻辑、订单处理以及用户权限管理。

## 技术栈

### 后端技术
*   **核心框架**: Spring Boot 2.x
*   **ORM 框架**: MyBatis-Plus (简化数据库操作，提供自动填充、逻辑删除等特性)
*   **数据库**: MySQL 5.7+ / 8.0
*   **缓存**: Redis (用于短信验证码存储、热点套餐数据缓存、分布式Session等)
*   **安全与工具**: Lombok, Jackson, Filter (登录拦截)

### 前端技术
*   **后台管理 (PC端)**: Vue.js 2.x, Element-UI, Axios
*   **用户端 (移动端)**: Vue.js (Mobile), Vant UI (移动端组件库)

## 核心功能模块

### 后台管理 (Admin)
*   **员工管理**: 员工账号的登录、状态控制、信息维护（CRUD）。
*   **分类管理**: 支持菜品分类（如：热销、主食、饮料）和套餐分类的动态管理。
*   **菜品管理**: 包含菜品的图片上传、信息编辑、口味配置、启停售状态切换。
*   **套餐管理**: 菜品的组合打包销售，支持关联具体菜品并设置份数。
*   **订单管理**: 查看订单列表、取消/派送订单、订单明细查看。
*   **公共模块**: 文件上传与下载（统一处理图片资源）。

### 用户端 (Client)
*   **用户登录**: 基于手机号和短信验证码的登录方式。
*   **点餐浏览**: 按分类查看菜单，加入购物车，选择菜品口味。
*   **购物车**: 实时计算价格，修改数量，清空购物车。
*   **下单支付**: 选择收货地址，提交订单。
*   **个人中心**: 查看历史订单，地址管理。

## 项目结构

项目采用标准的 Maven/Gradle 多模块结构，后端主要逻辑位于 `src/main/java/com/zrrd/reggie` 下：

```text
reggie_take_out/
├── src/main/java/com/zrrd/reggie/
│   ├── common/                  # 公共组件
│   │   ├── R.java               # 统一响应结果封装 (ResultBody)
│   │   ├── ThreadLocalUtil.java # 线程本地变量工具(存储当前登录用户ID)
│   │   └── ValidateCodeUtils.java # 验证码生成工具
│   ├── config/                  # 配置类
│   │   ├── MyMetaObjecthandler.java # MyBatis-Plus 自动填充处理器 (自动填充创建/更新时间)
│   │   ├── MybatisPlusConfig.java   # MyBatis-Plus 配置(分页插件等)
│   │   └── WebMvcConfig.java   # Web MVC 配置(静态资源映射、拦截器注册)
│   ├── bean/                    # 实体类与数据传输对象(DTO)
│   │   ├── Dish.java            # 菜品实体
│   │   ├── DishDto.java         # 菜品数据传输对象(包含口味列表)
│   │   ├── Orders.java          # 订单实体
│   │   ├── OrdersDto.java       # 订单扩展对象(包含订单详情列表)
│   │   ├── Setmeal.java         # 套餐实体
│   │   └── User.java            # 用户实体
│   ├── controller/              # 控制器(API接口)
│   │   ├── EmployeeController.java
│   │   ├── DishController.java
│   │   ├── OrderController.java
│   │   ├── SetmealController.java
│   │   ├── ShoppingCartController.java
│   │   └── UserController.java
│   ├── filter/                  # 过滤器
│   │   └── LoginCheckFilter.java # 全局登录拦截器
│   ├── mapper/                  # Mapper接口
│   └── service/                 # 业务逻辑层
│       └── impl                 # 业务实现类
└── src/main/resources/
    ├── application.yml          # 核心配置文件
    ├── backend/                 # 后台管理前端源码 (Vue)
    └── front/                   # 用户端前端源码 (H5/Vue)
```

## 快速开始

### 环境要求
*   JDK 1.8+
*   MySQL 5.7+ (建议 8.0)
*   Redis 3.0+
*   Maven 3.6+

### 1. 数据库配置
1.  创建数据库 `reggie`。
2.  执行数据库初始化脚本（通常位于项目根目录或SQL文件目录下），完成表结构和基础数据（员工账号、分类数据）的创建。

### 2. 后端配置
1.  修改 `src/main/resources/application.yml` 中的数据库连接信息。
    ```yaml
    datasource:
      driver-class-name: com.mysql.cj.jdbc.Driver
      url: jdbc:mysql://localhost:3306/reggie
      username: root
      password: yourpassword
    ```
2.  配置 Redis 连接密码（如果需要）。
3.  确保 Redis 服务已启动。

### 3. 运行后端
直接运行 `ReggieApplication.java` 中的 `main` 方法。
*   默认端口: **8080**
*   后台管理地址: `http://localhost:8080/backend/index.html` (需单独构建前端资源或配置静态资源映射)

### 4. 前端部署
*   **后台管理**: 使用 `npm install` 安装依赖后，`npm run dev` 本地运行或 `npm run build` 打包部署到 Nginx。
*   **用户端**: 同理，在 `front` 目录下构建后部署，或直接访问静态页面。

## API 概览 (部分)

| 模块 | 请求路径 | 方法 | 说明 |
| :--- | :--- | :--- | :--- |
| **员工** | `/employee/login` | POST | 员工登录 |
| **员工** | `/employee/page` | GET | 分页查询员工 |
| **菜品** | `/dish/page` | GET | 分页查询菜品 |
| **菜品** | `/dish` | POST | 新增菜品(含口味) |
| **套餐** | `/setmeal` | POST | 新增套餐 |
| **订单** | `/order/submit` | POST | 用户提交订单 |
| **购物车** | `/shoppingCart/add` | POST | 添加购物车 |
| **用户** | `/user/sendMsg` | POST | 发送手机验证码 |

## 许可证

本项目仅供学习交流使用。