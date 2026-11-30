# API管理平台使用文档

## 1. 简介

本文档介绍了若依管理系统中集成的API管理平台，包括Swagger和Knife4j的使用方法。API管理平台用于查看和测试系统中的所有API接口，方便前后端开发人员进行接口对接。

## 2. 访问地址

### 2.1 Swagger UI

- 访问地址：<http://localhost:8080/swagger-ui.html>（对应 `springdoc.swagger-ui.path` 配置）
- 简介：Swagger官方提供的API文档界面，功能基础但简洁明了
- 简单来说可以用来查看给API接口的请求（request）和响应（response）的参数。

### 2.2 Knife4j

- 访问地址：<http://localhost:8080/doc.html>
- 简介：基于Swagger的增强版API文档界面，提供了更多实用功能
- 简单来说可以显示数据库各个字段属性，并进行API接口的调试

<br />

<br />

<br />

> 文档扫描包为 `com.ruoyi.web.controller`，因此 `ruoyi-admin`（框架/系统管理）与 `vatti-cms`（产品、分类、客户、轮播、资讯、公共接口）两个模块的控制器都会出现在同一分组中；`/cms/public/**` 匿名接口也可直接调试。

查看并测试 /system/product/list 的API接口

<http://localhost:8080/doc.html#/%E6%89%80%E6%9C%89%E6%A8%A1%E5%9D%97/sys-product-controller/list_4>

<br />

<br />

<br />

<br />

<br />

<br />

## 3. Swagger UI使用指南

### 3.1 接口浏览

1. 打开Swagger UI地址
2. 在顶部的下拉菜单中选择API分组（默认为"所有模块"）
3. 展开各个控制器，查看具体的API接口
4. 点击接口名称，查看接口详情，包括请求参数、响应格式等

### 3.2 接口测试

1. 点击接口名称，展开接口详情
2. 点击"Try it out"按钮
3. 填写请求参数（如果有）
4. 点击"Execute"按钮发送请求
5. 在下方查看响应结果，包括状态码、响应头和响应体

## 4. Knife4j使用指南

### 4.1 接口浏览

1. 打开Knife4j地址
2. 在左侧导航栏中选择API分组
3. 展开各个控制器，查看具体的API接口
4. 点击接口名称，查看接口详情，包括请求参数、响应格式等

### 4.2 接口测试

1. 点击接口名称，展开接口详情
2. 点击"调试"按钮
3. 在弹出的调试窗口中填写请求参数
4. 点击"发送"按钮发送请求
5. 在下方查看响应结果，包括状态码、响应头和响应体

### 4.3 高级功能

- **文档导出**：支持导出API文档为Markdown、HTML、PDF等格式
- **接口搜索**：在顶部搜索框中输入关键字，快速查找接口
- **接口排序**：支持按接口名称、请求方式等排序
- **全局参数**：设置全局请求参数，如认证token

## 5. 认证配置

### 5.1 登录认证

1. 打开Knife4j地址
2. 点击顶部的"Authorize"按钮
3. 在弹出的认证窗口中，在"Value"字段中输入登录后获取的token
4. 格式：`Bearer {token}`（注意Bearer后面有一个空格）
5. 点击"Authorize"按钮完成认证
6. 之后的所有请求都会自动携带该token

### 5.2 获取token

1. 先登录系统，获取登录凭证
2. 调用`/login`接口，传入用户名和密码
3. 从响应中获取`token`字段的值

## 6. 前端项目集成

### 6.1 ruoyi-ui项目

1. 项目中已集成Swagger文档查看页面，路径：`src/views/tool/swagger/index.vue`
2. 可以通过系统菜单"工具" -> "Swagger"访问
3. 该页面直接嵌入了Swagger UI，方便在系统内部查看API文档

### 6.2 vatti项目

1. 可以在浏览器中直接访问Knife4j地址查看API文档
2. 也可以参考ruoyi-ui的实现，在vatti项目中添加Swagger文档查看页面

## 7. 配置说明

### 7.1 依赖配置

- 在根 `pom.xml` 中统一管理以下依赖版本（`ruoyi-admin` 引入）：
  - springdoc-openapi-starter-webmvc-ui：Swagger核心依赖（当前 2.8.16）
  - knife4j-openapi3-jakarta-spring-boot-starter：Knife4j增强依赖

### 7.2 资源配置

- 在`ResourcesConfig.java`中配置了静态资源路径：
  - `/swagger-ui/**`：Swagger UI静态资源
  - `/doc.html`：Knife4j静态资源

### 7.3 安全配置

- 在`SecurityConfig.java`中配置了访问路径权限：
  - `/swagger-ui.html`：允许匿名访问
  - `/v3/api-docs/**`：允许匿名访问
  - `/swagger-ui/**`：允许匿名访问
  - `/doc.html`：允许匿名访问
  - `/webjars/**`：允许匿名访问

### 7.4 API文档配置

- 在`SwaggerConfig.java`中配置了API文档信息：
  - 标题：若依管理系统\_接口文档
  - 描述：用于管理集团旗下公司的人员信息,具体包括XXX,XXX模块...
  - 版本：根据系统版本自动生成
  - 认证方式：Bearer Token

## 8. 常见问题

### 8.1 无法访问API文档

- 检查应用是否正常运行
- 检查访问地址是否正确
- 检查防火墙是否阻止了访问
- 检查SecurityConfig.java中是否配置了正确的访问权限

### 8.2 接口测试失败

- 检查是否正确配置了认证token
- 检查请求参数是否正确
- 检查接口是否存在权限限制
- 查看应用日志，了解具体错误信息

### 8.3 接口文档不完整

- 检查控制器是否添加了Swagger注解
- 检查模型类是否添加了Swagger注解
- 重新启动应用，刷新API文档

## 9. 最佳实践

1. **规范命名**：接口名称和参数名称应清晰明了，便于理解
2. **添加注释**：使用Swagger注解为接口和参数添加详细注释
3. **统一格式**：保持API响应格式的一致性，便于前端处理
4. **定期更新**：当接口发生变化时，及时更新API文档
5. **充分测试**：在开发过程中使用API管理平台测试接口，确保接口正常工作

## 10. 总结

API管理平台（Swagger和Knife4j）是前后端开发的重要工具，它不仅提供了清晰的API文档，还支持在线接口测试，大大提高了开发效率。通过本文档的指导，您应该能够熟练使用API管理平台，为开发工作提供便利。
