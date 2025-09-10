# 智能饮食推荐与分析系统 API 文档

## 系统概述

这是一个基于Java的智能饮食推荐与分析系统的后端API文档，提供用户认证、食谱管理、食物数据库查询、食谱分析和营养推荐等功能。

## 基础信息

- **基础URL**：`https://trkdtsdzlvxl.sealosbja.site/`
- **请求方式**：GET, POST, DELETE
- **认证方式**：JWT Token（除注册和登录接口外，其他接口需要在请求头中添加 `Authorization: Bearer {token}`）

## 响应格式

### 成功响应
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {}
}
```

### 失败响应
```json
{
  "code": 错误码,
  "message": "错误消息"
}
```

### 分页响应
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "total": 总条数,
    "page": 当前页码,
    "pageSize": 每页条数,
    "records|recipes|foods": []
  }
}
```

## 接口详情

### 一、用户认证接口

#### 1. 用户注册
- **路径**：`/auth/register`
- **方法**：POST
- **请求体**：
```json
{
  "username": "用户名",
  "password": "密码",
  "email": "邮箱"
}
```
- **成功返回**：
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "userId": "用户ID",
    "username": "用户名",
    "email": "邮箱",
    "token": "JWT Token"
  }
}
```
- **失败返回**：
```json
{
  "code": 400,
  "message": "错误消息（如：用户名已存在）"
}
```

#### 2. 用户登录
- **路径**：`/auth/login`
- **方法**：POST
- **请求体**：
```json
{
  "username": "用户名",
  "password": "密码"
}
```
- **成功返回**：
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "userId": "用户ID",
    "username": "用户名",
    "email": "邮箱",
    "token": "JWT Token"
  }
}
```
- **失败返回**：
```json
{
  "code": 401,
  "message": "错误消息（如：用户名或密码错误）"
}
```

#### 3. 获取当前用户信息
- **路径**：`/auth/me`
- **方法**：GET
- **请求头**：`Authorization: Bearer {token}`
- **成功返回**：
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "userId": "用户ID",
    "username": "用户名",
    "email": "邮箱",
    // 其他用户信息
  }
}
```
- **失败返回**：
```json
{
  "code": 401,
  "message": "未提供token" 或 "无效的token"
}
```
或
```json
{
  "code": 404,
  "message": "用户不存在"
}
```

### 二、食谱管理接口

#### 1. 获取所有食谱分类
- **路径**：`/recipes/categories`
- **方法**：GET
- **请求头**：`Authorization: Bearer {token}`
- **成功返回**：
```json
{
  "code": 200,
  "message": "操作成功",
  "data": [
    {
      "categoryId": "分类ID",
      "categoryName": "分类名称"
    },
    // 更多分类
  ]
}
```
- **失败返回**：
```json
{
  "code": 401,
  "message": "未提供token" 或 "无效的token"
}
```
或
```json
{
  "code": 500,
  "message": "服务器内部错误"
}
```

#### 2. 获取分类下的食谱列表
- **路径**：`/recipes/category/{categoryId}`
- **方法**：GET
- **请求头**：`Authorization: Bearer {token}`
- **请求参数**：
  - `page`：当前页码，默认为1
  - `pageSize`：每页条数，默认为10
- **成功返回**：
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "total": 总条数,
    "page": 当前页码,
    "pageSize": 每页条数,
    "recipes": [
      {
        "recipeId": "食谱ID",
        "recipeName": "食谱名称",
        "description": "食谱描述",
        "calories": 热量,
        "prepTime": "准备时间",
        "cookTime": "烹饪时间",
        "difficulty": "难度等级",
        "imageUrl": "图片URL"
      },
      // 更多食谱
    ]
  }
}
```
- **失败返回**：
```json
{
  "code": 401,
  "message": "未提供token" 或 "无效的token"
}
```
或
```json
{
  "code": 400,
  "message": "请求参数错误"
}
```

#### 3. 获取食谱详情
- **路径**：`/recipes/detail/{recipeId}`
- **方法**：GET
- **请求头**：`Authorization: Bearer {token}`
- **成功返回**：
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "recipeId": "食谱ID",
    "recipeName": "食谱名称",
    "description": "食谱描述",
    "ingredients": [
      {
        "name": "食材名称",
        "amount": 数量,
        "unit": "单位"
      },
      // 更多食材
    ],
    "instructions": ["步骤1", "步骤2", "步骤3"],
    "nutritionInfo": {
      "calories": 热量,
      "protein": 蛋白质,
      "fat": 脂肪,
      "carbohydrates": 碳水化合物,
      // 其他营养成分
    },
    "prepTime": "准备时间",
    "cookTime": "烹饪时间",
    "difficulty": "难度等级",
    "imageUrl": "图片URL"
  }
}
```
- **失败返回**：
```json
{
  "code": 401,
  "message": "未提供token" 或 "无效的token"
}
```
或
```json
{
  "code": 404,
  "message": "食谱不存在"
}
```

#### 4. 搜索食谱
- **路径**：`/recipes/search`
- **方法**：GET
- **请求头**：`Authorization: Bearer {token}`
- **请求参数**：
  - `keyword`：搜索关键词
  - `categoryId`：分类ID（可选）
  - `minCalories`：最小热量（可选）
  - `maxCalories`：最大热量（可选）
  - `page`：当前页码，默认为1
  - `pageSize`：每页条数，默认为10
- **成功返回**：
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "total": 总条数,
    "page": 当前页码,
    "pageSize": 每页条数,
    "recipes": [
      {
        "recipeId": "食谱ID",
        "recipeName": "食谱名称",
        "description": "食谱描述",
        "calories": 热量,
        "prepTime": "准备时间",
        "cookTime": "烹饪时间",
        "difficulty": "难度等级",
        "imageUrl": "图片URL"
      },
      // 更多食谱
    ]
  }
}
```
- **失败返回**：
```json
{
  "code": 401,
  "message": "未提供token" 或 "无效的token"
}
```
或
```json
{
  "code": 400,
  "message": "请求参数错误"
}
```

### 三、食物数据库接口

#### 1. 搜索食物
- **路径**：`/foods/search`
- **方法**：GET
- **请求头**：`Authorization: Bearer {token}`
- **请求参数**：
  - `keyword`：搜索关键词
  - `page`：当前页码，默认为1
  - `pageSize`：每页条数，默认为10
- **成功返回**：
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "total": 总条数,
    "page": 当前页码,
    "pageSize": 每页条数,
    "foods": [
      {
        "foodId": "食物ID",
        "foodName": "食物名称",
        "calories": 热量,
        "mainCategory": "主分类",
        "subCategory": "子分类"
      },
      // 更多食物
    ]
  }
}
```
- **失败返回**：
```json
{
  "code": 401,
  "message": "未提供token" 或 "无效的token"
}
```
或
```json
{
  "code": 400,
  "message": "请求参数错误"
}
```

#### 2. 获取食物详情
- **路径**：`/foods/detail/{foodId}`
- **方法**：GET
- **请求头**：`Authorization: Bearer {token}`
- **成功返回**：
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "foodId": "食物ID",
    "foodName": "食物名称",
    "description": "食物描述",
    "mainCategory": "主分类",
    "subCategory": "子分类",
    "nutritionInfo": {
      "calories": 热量,
      "protein": 蛋白质,
      "fat": 脂肪,
      "carbohydrates": 碳水化合物,
      "fiber": 膳食纤维,
      "sugar": 糖分,
      "sodium": 钠,
      "calcium": 钙,
      "iron": 铁,
      // 其他营养成分
    },
    "servingSize": "每份重量",
    "units": ["克", "毫升", "片", "个"],
    "imageUrl": "图片URL"
  }
}
```
- **失败返回**：
```json
{
  "code": 401,
  "message": "未提供token" 或 "无效的token"
}
```
或
```json
{
  "code": 404,
  "message": "食物不存在"
}
```

### 四、食谱分析接口

#### 1. 分析食谱营养成分
- **路径**：`/analysis/analyze`
- **方法**：POST
- **请求头**：`Authorization: Bearer {token}`
- **请求体**：
```json
{
  "ingredients": [
    {
      "name": "食材名称",
      "amount": 数量,
      "unit": "单位"
    },
    // 更多食材
  ]
}
```
- **成功返回**：
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "analysisId": "分析记录ID",
    "totalNutrition": {
      "calories": 总热量,
      "protein": 总蛋白质,
      "fat": 总脂肪,
      "carbohydrates": 总碳水化合物,
      // 其他营养成分
    },
    "ingredients": [
      {
        "name": "食材名称",
        "amount": 数量,
        "unit": "单位",
        "nutritionInfo": {
          "calories": 热量,
          "protein": 蛋白质,
          // 其他营养成分
        }
      },
      // 更多食材
    ],
    "recommendations": ["推荐1", "推荐2", "推荐3"],
    "analysisTime": "分析时间"
  }
}
```
- **失败返回**：
```json
{
  "code": 401,
  "message": "未提供token" 或 "无效的token"
}
```
或
```json
{
  "code": 400,
  "message": "请求参数错误"
}
```

#### 2. 获取历史分析记录
- **路径**：`/analysis/history`
- **方法**：GET
- **请求头**：`Authorization: Bearer {token}`
- **请求参数**：
  - `page`：当前页码，默认为1
  - `pageSize`：每页条数，默认为10
- **成功返回**：
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "total": 总条数,
    "page": 当前页码,
    "pageSize": 每页条数,
    "records": [
      {
        "analysisId": "分析记录ID",
        "totalCalories": 总热量,
        "protein": 总蛋白质,
        "fat": 总脂肪,
        "carbohydrates": 总碳水化合物,
        "analysisTime": "分析时间",
        "ingredientCount": 食材数量
      },
      // 更多记录
    ]
  }
}
```
- **失败返回**：
```json
{
  "code": 401,
  "message": "未提供token" 或 "无效的token"
}
```
或
```json
{
  "code": 500,
  "message": "服务器内部错误"
}
```

#### 3. 获取分析记录详情
- **路径**：`/analysis/detail/{recordId}`
- **方法**：GET
- **请求头**：`Authorization: Bearer {token}`
- **成功返回**：
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "analysisId": "分析记录ID",
    "totalNutrition": {
      "calories": 总热量,
      "protein": 总蛋白质,
      "fat": 总脂肪,
      "carbohydrates": 总碳水化合物,
      // 其他营养成分
    },
    "ingredients": [
      {
        "name": "食材名称",
        "amount": 数量,
        "unit": "单位",
        "nutritionInfo": {
          "calories": 热量,
          "protein": 蛋白质,
          // 其他营养成分
        }
      },
      // 更多食材
    ],
    "recommendations": ["推荐1", "推荐2", "推荐3"],
    "analysisTime": "分析时间"
  }
}
```
- **失败返回**：
```json
{
  "code": 401,
  "message": "未提供token" 或 "无效的token"
}
```
或
```json
{
  "code": 404,
  "message": "记录不存在"
}
```

#### 4. 删除分析记录
- **路径**：`/analysis/delete/{recordId}`
- **方法**：DELETE
- **请求头**：`Authorization: Bearer {token}`
- **成功返回**：
```json
{
  "code": 200,
  "message": "操作成功",
  "data": null
}
```
- **失败返回**：
```json
{
  "code": 401,
  "message": "未提供token" 或 "无效的token"
}
```
或
```json
{
  "code": 404,
  "message": "记录不存在"
}
```

### 五、营养推荐接口

#### 1. 获取所有营养推荐标准
- **路径**：`/nutrition/standards`
- **方法**：GET
- **请求头**：`Authorization: Bearer {token}`
- **成功返回**：
```json
{
  "code": 200,
  "message": "操作成功",
  "data": [
    {
      "groupId": "人群ID",
      "groupName": "人群名称",
      "gender": "性别",
      "ageRange": "年龄段",
      "calories": "热量推荐",
      "protein": "蛋白质推荐",
      "fat": "脂肪推荐",
      "carbohydrates": "碳水化合物推荐",
      "fiber": "膳食纤维推荐",
      "sugar": "糖分推荐",
      // 其他营养成分推荐
    },
    // 更多标准
  ]
}
```
- **失败返回**：
```json
{
  "code": 401,
  "message": "未提供token" 或 "无效的token"
}
```
或
```json
{
  "code": 400,
  "message": "请求参数错误"
}
```

#### 2. 根据条件获取特定营养推荐标准
- **路径**：`/nutrition/standard`
- **方法**：GET
- **请求头**：`Authorization: Bearer {token}`
- **请求参数**：
  - `group`：人群类型
  - `gender`：性别
  - `ageRange`：年龄段
- **成功返回**：
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "groupId": "人群ID",
    "groupName": "人群名称",
    "gender": "性别",
    "ageRange": "年龄段",
    "calories": "热量推荐",
    "protein": "蛋白质推荐",
    "fat": "脂肪推荐",
    "carbohydrates": "碳水化合物推荐",
    "fiber": "膳食纤维推荐",
    "sugar": "糖分推荐",
    // 其他营养成分推荐
  }
}
```
- **失败返回**：
```json
{
  "code": 401,
  "message": "未提供token" 或 "无效的token"
}
```
或
```json
{
  "code": 400,
  "message": "请求参数错误"
}
```

## 错误码说明

| 错误码 | 说明 |
|-------|------|
| 400 | 请求参数错误或处理失败 |
| 401 | 未提供token或token无效 |
| 404 | 请求的资源不存在 |
| 405 | 不支持的请求方法 |
| 500 | 服务器内部错误 |

## 注意事项

1. 所有需要认证的接口必须在请求头中添加 `Authorization: Bearer {token}`
2. 分页查询接口的默认页码为1，默认每页条数为10
3. 日期时间格式均为ISO 8601标准
4. 所有参数请确保格式正确，特别是数字、日期等类型的参数
5. 对于批量操作，单次操作的数据量建议不超过100条