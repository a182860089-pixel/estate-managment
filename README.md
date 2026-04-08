# 智慧社区物业综合管理平台

基于前后端分离架构的智慧社区物业综合管理平台，覆盖管理员后台、物业员工工作台和业主微信小程序三类入口，支持房产住户管理、收费账单、报事报修、公告发布、巡检和运营看板。

## 技术栈

- 后端：Spring Boot 2.7、Spring Security、JWT、Spring Data JPA、MySQL
- 管理端 / 员工端：Vue 3、Vite、Element Plus
- 业主端：微信小程序

## 目录结构

```text
backend/                 Spring Boot 后端
frontend/                前端工作区
  apps/admin-web/        管理员后台
  apps/staff-workbench/  物业员工工作台
  apps/owner-mini/       预留的 H5 业主端工程（当前不作为默认入口）
  packages/api-client/   共享接口客户端
db/                      数据库脚本
docs/                    架构、接口、安全、数据库设计文档
pages/                   根目录原生微信小程序页面
components/              小程序公共组件
scripts/                 启停脚本
tools/                   本地工具链（JDK / Node）
utils/                   小程序接口封装和格式化工具
```

## 演示账号

- 管理员：`admin / admin123`
- 物业员工：`staff01 / staff123`
- 业主：`owner01 / owner123`

## 本地环境

- JDK：`11`
- 数据库：MySQL 8
- Node.js：`tools/node-v24.14.1-win-x64`

## 数据库配置

运行配置见 [application.yml](C:/Users/admin/Desktop/estate%20managment/backend/src/main/resources/application.yml)。

- 数据库名：`smart_community`
- 用户名：`root`
- 密码：`123456789`

初始化脚本见 [schema.sql](C:/Users/admin/Desktop/estate%20managment/db/schema.sql)。

## 一键启动

在项目根目录运行：

```cmd
scripts\start-all.cmd
```

启动后默认访问地址：

- 后端接口：`http://localhost:8080/`
- 管理员后台：`http://localhost:5173/`
- 员工工作台：`http://localhost:5174/`

停止服务：

```cmd
scripts\stop-all.cmd
```

## 单独启动

### 后端

```powershell
cd backend
.\gradlew.bat test
.\gradlew.bat bootRun
```

### 前端

```powershell
cd frontend
pnpm install
pnpm dev:admin
pnpm dev:staff
```

## 微信小程序

根目录提供一套原生微信小程序演示工程，可直接用微信开发者工具打开当前项目根目录。

建议设置：

- 清缓存后重新编译
- 在“详情”里关闭合法域名校验，仅用于本地联调
- 小程序联调地址以 [api.js](C:/Users/admin/Desktop/estate%20managment/utils/api.js) 中配置的局域网 API 地址为准

## 参考文档

- [总体架构](C:/Users/admin/Desktop/estate%20managment/docs/architecture.md)
- [数据库设计](C:/Users/admin/Desktop/estate%20managment/docs/database-design.md)
- [接口规范](C:/Users/admin/Desktop/estate%20managment/docs/api-spec.md)
- [安全设计](C:/Users/admin/Desktop/estate%20managment/docs/security-design.md)
