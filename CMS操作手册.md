# CMS 操作手册与验收说明

> 适用版本：CMS 五日改造（Day1 ~ Day5）
> 更新日期：2026-11-30

## 一、启动与访问

| 端 | 目录 | 启动方式 | 地址 |
|---|---|---|---|
| 后端 | `ruoyi-admin`（启动模块，业务在 `vatti-cms`） | `java -jar ruoyi-admin/target/ruoyi-admin.jar` | http://localhost:8080 |
| 管理后台 | `ruoyi-ui` | `npm run dev` | http://localhost:5174 |
| 官网前台 | `vatti` | `npm run dev` | http://localhost:80 |

数据库：`ry-vue`（本地账号 `test / test123456`，见 `ruoyi-admin/src/main/resources/application-druid.yml`）；Redis：`localhost:6379`。启动顺序建议：MySQL/Redis → 后端 → 管理后台 → 官网。

> 业务代码（产品、分类、规格、客户、轮播、资讯、审核日志）位于 `vatti-cms` 模块，框架与系统管理代码仍位于 `ruoyi-admin` / `ruoyi-system`。

## 二、演示账号

| 账号 | 密码 | 角色 | 说明 |
|---|---|---|---|
| admin | admin123 | 超级管理员 | 全部权限 |
| cms_editor | admin123 | CMS编辑 | 新增/编辑/提交审核，不可发布、不可删除 |
| cms_auditor | admin123 | CMS审核 | 审核通过/驳回、发布/下架 |
| cms_admin | admin123 | CMS管理员 | 内容全部权限 + 分类/客户管理 |

## 三、内容状态机

```
草稿(0) --提交审核--> 待审核(1) --审核通过/发布--> 已发布(2) --下架--> 已下架(3)
   ^                        |                                              |
   |                    驳回(意见必填)                                  重新编辑
   +------------------------+----------------------------------------------+
```

| 操作 | 合法流转 | 所需权限 |
|---|---|---|
| 提交审核 | 0 → 1 | `system:product:submit` |
| 审核通过 / 发布 | 1 → 2 | `system:product:audit` / `system:product:publish` |
| 驳回 | 1 → 0（意见必填） | `system:product:audit` |
| 下架 | 2 → 3 | `system:product:publish` |
| 重新编辑 | 3 → 0 | `system:product:edit` |

每次流转写入 `cms_audit_log`（操作人、动作、意见、时间），同时记录操作日志。

## 四、操作路径

- 产品：后台「产品中心 → 产品管理」→ 新增/修改（含副标题、排序、SEO）→ 提交审核 → 审核通过/发布 → 下架 → 重新编辑；操作列「前台预览」可直接查看官网详情。
- 分类：后台「产品中心 → 产品分类」→ 维护名称、图标、图片、排序、状态；被产品引用的分类不可删除。
- 轮播：后台「内容管理 → 轮播管理」→ 新增图片、跳转链接、位置（首页轮播选 `home`）、排序、起止时间、状态。
- 资讯：后台「内容管理 → 资讯管理」→ 维护分类、标题、摘要、封面、正文（富文本自动清洗）、作者、来源、发布时间、状态。
- 客户：后台「客户管理 → 客户列表」→ 分页查询、新增、修改、状态切换、重置密码、导出。

## 五、权限矩阵

| 功能 | CMS编辑 | CMS审核 | CMS管理员 |
|---|---|---|---|
| 产品查看/预览 | ✔ | ✔ | ✔ |
| 产品新增/修改 | ✔ | ✘ | ✔ |
| 提交审核 | ✔ | ✘ | ✔ |
| 审核通过/驳回 | ✘ | ✔ | ✔ |
| 发布/下架 | ✘ | ✔ | ✔ |
| 产品删除 | ✘ | ✘ | ✔ |
| 轮播/资讯查询 | ✔ | ✔ | ✔ |
| 轮播/资讯新增/修改 | ✔ | ✘ | ✔ |
| 轮播/资讯删除 | ✘ | ✘ | ✔ |
| 分类管理 | 查看 | 查看 | ✔ |
| 客户管理 | ✘ | ✘ | ✔ |

## 六、前台公共接口（匿名，仅返回已发布且生效内容）

| 接口 | 说明 |
|---|---|
| `GET /cms/public/products` | 已发布产品分页（`pageNum`、`pageSize`≤100、`categoryId`、`productName`） |
| `GET /cms/public/products/{id}` | 已发布产品详情，未发布返回 404 |
| `GET /cms/public/products/{id}/specs` | 已发布产品规格参数 |
| `GET /cms/public/categories` | 启用的产品分类 |
| `GET /cms/public/banners?position=home` | 生效期内轮播 |
| `GET /cms/public/articles` | 已发布资讯分页 |
| `GET /cms/public/articles/{id}` | 已发布资讯详情，未发布返回 404 |
| `GET /cms/public/article-categories` | 启用的资讯分类 |

公共接口已屏蔽 `createBy`、`updateBy`、`auditBy`、`auditRemark`、`version`、`remark` 等内部字段。

## 七、安全与性能

- 上传白名单：jpg/jpeg/png/webp/gif，单文件 ≤5MB，上传记录写入 `sys_file_info`。
- 富文本清洗：资讯正文保存与更新时移除 `script/style/iframe/form`、`on*` 事件属性与 `javascript:` 协议。
- 分页上限：公共接口与客户列表单页最多 100 条。
- 并发保护：产品更新使用 `version` 乐观锁，冲突提示“内容已被他人修改，请刷新后重试”。
- 登录限流：后台登录与客户登录均限制 10 次/60 秒/IP，超限提示“访问过于频繁，请稍后再试”。
- 缓存：产品分类、首页轮播（按位置）Redis 缓存 10 分钟；后台分类/轮播新增、修改、删除、启停后自动清除缓存。
- 定时生效：公共产品与资讯均按 `publish_time` 过滤，发布时间未到的内容前台不可见（列表不返回、详情返回 404）。
- 索引：`sys_product(category_id, product_status, sort_no)`、`cms_article(category_id, status, publish_time)`、`cms_banner(position, status, sort_no)`。

## 八、验收记录（Day5）

| 检查项 | 结果 |
|---|---|
| 公共产品/分类/轮播/资讯/规格接口 | 通过（产品 12、分类 8、轮播 3、资讯 2） |
| 公共接口字段脱敏、分页上限 | 通过 |
| 非图片文件上传拦截、合法图片上传 | 通过 |
| 资讯富文本脚本与事件属性清洗 | 通过 |
| 产品管理/分类树/轮播/资讯/客户列表接口 | 通过 |
| 官网首页轮播、产品列表与筛选、资讯列表/详情 | 通过（控制台无报错） |
| 分类/轮播 Redis 缓存与后台变更失效 | 通过 |
| 发布时间未到的产品前台隐藏、详情 404 | 通过 |
| 登录限流（10 次/60 秒/IP） | 通过 |
| 越权访问（编辑发布、审核查客户） | 403 |
| 后端打包重启、管理端编译 | 通过 |

## 九、数据库脚本

| 脚本 | 内容 |
|---|---|
| `sql/cms/V1__cms_init.sql` | CMS 表结构、字段扩展、字典与菜单 |
| `sql/cms/V2__cms_day2.sql` | Day2 菜单与按钮权限 |
| `sql/cms/V3__cms_day4.sql` | 客户按钮权限、CMS 三角色与演示账号 |
| `sql/cms/V4__cms_day5.sql` | 索引、脏数据清理、分类图标、演示轮播/资讯 |

回滚脚本：`sql/cms/V1__rollback.sql`。
