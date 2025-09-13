# 🎬 MovieRating - 电影评分系统

一个基于Spring Boot的现代化电影评分与推荐系统，提供用户注册登录、电影管理、评分评论、智能推荐等功能，并配备美观的前端界面和丰富的数据可视化图表。

## ✨ 功能特色

### 🔐 用户认证系统
- **用户注册/登录**：基于JWT的安全认证
- **密码加密**：使用BCrypt进行密码哈希
- **Token管理**：支持登出和Token黑名单机制
- **会话管理**：安全的用户会话控制

### 🎭 电影管理
- **电影CRUD**：完整的电影信息增删改查
- **电影详情**：丰富的电影信息展示
- **类型标签**：支持多类型电影分类
- **图片展示**：电影海报和截图展示

### ⭐ 评分评论系统
- **电影评分**：1-5星评分系统
- **用户评论**：详细的电影评论功能
- **评分统计**：实时计算平均评分
- **个人中心**：用户评分和评论历史

### 📊 智能推荐分析
- **热门电影**：基于评分次数的热门电影排行
- **性别偏好**：分析不同性别的电影偏好
- **年龄段分析**：各年龄段对电影的评分分布
- **类型排行**：各类型电影的热门排行
- **数据可视化**：使用ECharts展示丰富的图表

### 🎨 现代化前端
- **响应式设计**：适配各种设备屏幕
- **单页应用**：流畅的用户体验
- **美观界面**：现代化的UI设计
- **交互丰富**：模态框、动画效果等

## 🛠️ 技术栈

### 后端技术
- **Spring Boot 2.6.13** - 主框架
- **MyBatis Plus 3.5.1** - ORM框架
- **MySQL** - 数据库
- **JWT** - 身份认证
- **Spring Security** - 密码加密
- **Swagger 3.0** - API文档
- **Hutool** - 工具库

### 前端技术
- **HTML5/CSS3** - 页面结构样式
- **JavaScript ES6+** - 交互逻辑
- **ECharts 5.4.3** - 数据可视化
- **Axios** - HTTP请求
- **Font Awesome** - 图标库

### 开发工具
- **Maven** - 项目管理
- **Lombok** - 代码简化
- **Spring Boot DevTools** - 开发工具

## 📋 系统要求

- **Java 11+**
- **Maven 3.6+**
- **MySQL 5.7+**
- **Node.js** (可选，用于前端开发)

## 🚀 快速开始

### 1. 克隆项目
```bash
git clone <repository-url>
cd MovieRating
```

### 2. 数据库配置
创建MySQL数据库并执行以下SQL：

```sql
CREATE DATABASE movie CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE movie;

-- 用户账户表
CREATE TABLE user_account (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(100),
    gender CHAR(1) CHECK (gender IN ('M', 'F')),
    age INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 电影信息表
CREATE TABLE movie (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    release_date DATE,
    duration INT,
    genres VARCHAR(500),
    director VARCHAR(100),
    cast VARCHAR(1000),
    poster_url VARCHAR(500),
    trailer_url VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 评分表
CREATE TABLE rating (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    movie_id BIGINT NOT NULL,
    score DECIMAL(2,1) NOT NULL CHECK (score >= 1.0 AND score <= 5.0),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY unique_user_movie (user_id, movie_id),
    FOREIGN KEY (user_id) REFERENCES user_account(id) ON DELETE CASCADE,
    FOREIGN KEY (movie_id) REFERENCES movie(id) ON DELETE CASCADE
);

-- 评论表
CREATE TABLE review (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    movie_id BIGINT NOT NULL,
    content TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES user_account(id) ON DELETE CASCADE,
    FOREIGN KEY (movie_id) REFERENCES movie(id) ON DELETE CASCADE
);
```

### 3. 配置文件
修改 `src/main/resources/application.properties`：

```properties
# 数据库配置
spring.datasource.url=jdbc:mysql://localhost:3306/movie
spring.datasource.username=your_username
spring.datasource.password=your_password

# JWT配置
jwt.secret=YourStrongSecretKeyHere
jwt.issuer=MovieRating
jwt.expiration.minutes=120
```

### 4. 运行项目
```bash
# 编译项目
mvn clean compile

# 运行项目
mvn spring-boot:run
```

### 5. 访问应用
- **前端界面**: http://localhost:8080
- **API文档**: http://localhost:8080/swagger-ui/

## 📁 项目结构

```
MovieRating/
├── src/main/java/com/soonmachine/movierating/
│   ├── MovieRatingApplication.java          # 启动类
│   ├── config/                              # 配置类
│   │   └── SwaggerConfig.java
│   └── modules/movie/                       # 电影模块
│       ├── config/                          # JWT配置
│       │   ├── JwtProperties.java
│       │   ├── JwtUtil.java
│       │   └── JwtBlacklistFilter.java
│       ├── controller/                      # 控制器层
│       │   ├── dto/                         # 数据传输对象
│       │   ├── UserAccountController.java
│       │   ├── MovieController.java
│       │   ├── RatingController.java
│       │   ├── ReviewController.java
│       │   └── RecommendationController.java
│       ├── service/                         # 服务层
│       │   ├── impl/                        # 服务实现
│       │   ├── UserAccountService.java
│       │   ├── MovieService.java
│       │   ├── RatingService.java
│       │   ├── ReviewService.java
│       │   ├── RecommendationService.java
│       │   └── TokenBlacklistService.java
│       ├── mapper/                          # 数据访问层
│       └── model/                           # 实体类
├── src/main/resources/
│   ├── application.properties               # 应用配置
│   ├── static/                              # 静态资源
│   │   ├── index.html                       # 主页面
│   │   ├── css/style.css                    # 样式文件
│   │   └── js/app.js                        # JavaScript逻辑
│   └── mapper/                              # MyBatis映射文件
└── pom.xml                                  # Maven配置
```

## 🔌 API接口

### 用户认证
- `POST /movie/userAccount/register` - 用户注册
- `POST /movie/userAccount/login` - 用户登录
- `POST /movie/userAccount/logout` - 用户登出

### 电影管理
- `GET /movie/movies` - 获取电影列表
- `GET /movie/movies/{id}` - 获取电影详情
- `POST /movie/movies` - 添加电影
- `PUT /movie/movies/{id}` - 更新电影
- `DELETE /movie/movies/{id}` - 删除电影

### 评分评论
- `POST /movie/ratings` - 添加评分
- `PUT /movie/ratings/{id}` - 更新评分
- `DELETE /movie/ratings/{id}` - 删除评分
- `POST /movie/reviews` - 添加评论
- `PUT /movie/reviews/{id}` - 更新评论
- `DELETE /movie/reviews/{id}` - 删除评论

### 推荐分析
- `GET /movie/recommendations/popular` - 热门电影
- `GET /movie/recommendations/gender/{gender}` - 性别偏好
- `POST /movie/recommendations/age-analysis` - 年龄段分析
- `GET /movie/recommendations/genre/{genre}` - 类型排行

## 📊 数据可视化

系统集成了ECharts图表库，提供丰富的数据可视化功能：

### 图表类型
- **柱状图** - 热门电影评分次数
- **对比图** - 男女评分偏好对比
- **饼图** - 年龄段评分分布
- **雷达图** - 类型电影多维度分析

### 交互功能
- 悬停显示详细信息
- 图例控制显示/隐藏
- 响应式自适应
- 数据导出功能

## 🔧 配置说明

### JWT配置
```properties
# JWT密钥（请修改为强密钥）
jwt.secret=YourStrongSecretKeyHere
# JWT发行者
jwt.issuer=MovieRating
# Token过期时间（分钟）
jwt.expiration.minutes=120
```

### 数据库配置
```properties
# 数据库连接
spring.datasource.url=jdbc:mysql://localhost:3306/movie
spring.datasource.username=root
spring.datasource.password=your_password
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
```

### MyBatis Plus配置
```properties
# 映射文件位置
mybatis-plus.mapper-locations=classpath:/mapper/**/*.xml
# 主键策略
mybatis-plus.global-config.db-config.id-type=auto
# 驼峰命名转换
mybatis-plus.configuration.map-underscore-to-camel-case=true
```

## 🎯 功能演示

### 用户注册登录
1. 访问首页，点击"登录"按钮
2. 选择"注册"标签页，填写用户信息
3. 注册成功后自动登录

### 电影管理
1. 登录后点击"电影"菜单
2. 点击"添加电影"按钮
3. 填写电影信息并选择类型标签
4. 支持编辑和删除电影

### 评分评论
1. 在电影详情页进行评分
2. 添加电影评论
3. 在个人中心查看历史记录

### 推荐分析
1. 点击"推荐分析"菜单
2. 查看热门电影排行榜
3. 分析性别偏好差异
4. 查看年龄段评分分布
5. 浏览各类型电影排行

## 🚀 部署说明

### 开发环境
```bash
# 启动开发服务器
mvn spring-boot:run
```

### 生产环境
```bash
# 打包应用
mvn clean package

# 运行JAR文件
java -jar target/MovieRating-0.0.1-SNAPSHOT.jar
```

### Docker部署（可选）
```dockerfile
FROM openjdk:11-jre-slim
COPY target/MovieRating-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

## 🤝 贡献指南

1. Fork 项目
2. 创建功能分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 打开 Pull Request

## 📝 更新日志

### v1.0.0 (2025-09-13)
- ✨ 初始版本发布
- 🔐 用户认证系统
- 🎭 电影管理功能
- ⭐ 评分评论系统
- 📊 智能推荐分析
- 🎨 现代化前端界面
- 📈 ECharts数据可视化

## 📄 许可证

本项目采用 MIT 许可证 - 查看 [LICENSE](LICENSE) 文件了解详情

## 👨‍💻 作者

**soonmachine**
- GitHub: [@soonmachine](https://github.com/soonmachine)

## 🙏 致谢

感谢以下开源项目的支持：
- [Spring Boot](https://spring.io/projects/spring-boot)
- [MyBatis Plus](https://baomidou.com/)
- [ECharts](https://echarts.apache.org/)
- [Swagger](https://swagger.io/)

---

⭐ 如果这个项目对你有帮助，请给它一个星标！
