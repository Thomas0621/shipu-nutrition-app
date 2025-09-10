# 智能饮食推荐与分析系统后端

这是一个基于Java的智能饮食推荐与分析系统的后端实现，提供用户认证、食谱管理、食物数据库查询、食谱分析和营养推荐等功能。

## 技术栈
- Java 17
- MySQL 数据库
- 内置的HttpServer (com.sun.net.httpserver)
- JWT 用于用户认证
- Gson 用于JSON处理

## 项目结构
```
src/main/java/com/shipu/
├── model/         # 数据模型
├── dao/           # 数据访问层
├── service/       # 业务逻辑层
├── controller/    # 控制器层
├── util/          # 工具类
├── config/        # 配置类
└── Main.java      # 主入口类
```

## 功能模块
1. **用户认证**：注册、登录、获取用户信息
2. **食谱管理**：获取食谱分类、获取分类下的食谱、搜索食谱、获取食谱详情
3. **食物数据库**：搜索食物、获取食物详情
4. **食谱分析**：分析食谱营养成分、获取历史分析记录、删除分析记录
5. **营养推荐**：获取营养推荐标准

## 配置要求
1. JDK 17 或更高版本
2. MySQL 数据库
3. Maven 用于依赖管理

## 数据库配置
修改 `src/main/java/com/shipu/config/DatabaseConfig.java` 文件中的数据库连接信息：
```java
private static final String URL = "jdbc:mysql://localhost:3306/diet_analysis?useSSL=false&serverTimezone=UTC";
private static final String USERNAME = "root";
private static final String PASSWORD = "password";
private static final String DRIVER_CLASS = "com.mysql.cj.jdbc.Driver";
```

## 构建与运行
1. 使用 Maven 构建项目：
```bash
mvn clean package
```

2. 运行项目：
```bash
java -jar target/diet-analysis-system.jar
```

或者直接运行 Main 类：
```bash
java -cp target/classes com.shipu.Main
```

## API 端点
系统提供了以下主要API端点：

### 用户认证
- POST /api/auth/register - 用户注册
- POST /api/auth/login - 用户登录
- GET /api/auth/me - 获取当前用户信息

### 食谱管理
- GET /api/recipes/categories - 获取所有食谱分类
- GET /api/recipes/category/{categoryId} - 获取分类下的食谱列表
- GET /api/recipes/detail/{recipeId} - 获取食谱详情
- GET /api/recipes/search - 搜索食谱

### 食物数据库
- GET /api/foods/search - 搜索食物
- GET /api/foods/detail/{foodId} - 获取食物详情

### 食谱分析
- POST /api/analysis/analyze - 分析食谱营养成分
- GET /api/analysis/history - 获取历史分析记录
- GET /api/analysis/detail/{recordId} - 获取分析记录详情
- DELETE /api/analysis/delete/{recordId} - 删除分析记录

### 营养推荐
- GET /api/nutrition/standards - 获取所有营养推荐标准
- GET /api/nutrition/standard - 根据人群、性别和年龄段获取营养推荐标准

## 依赖说明
项目使用以下主要依赖：
- MySQL 驱动：用于数据库连接
- JWT 库：用于用户认证
- Gson 库：用于JSON处理
- JUnit：用于单元测试

这些依赖已在 pom.xml 文件中配置，Maven 将自动下载并管理这些依赖。

## 注意事项
1. 确保数据库已创建并配置正确的连接信息
2. 运行前检查所有必要的表是否已创建
3. 对于生产环境，建议修改 JWT 的密钥和过期时间
4. 考虑添加适当的异常处理和日志记录以提高系统的稳定性和可维护性