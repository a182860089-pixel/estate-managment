# 总体架构设计

## 1. 架构目标

平台围绕收费、报修、巡检、公告和运营分析五条主线，构建统一数据源，支持多角色协同处理和管理层决策分析。

## 2. 总体架构

```mermaid
flowchart LR
    Owner[业主端 H5/小程序]
    Staff[物业员工 PC 工作台]
    Admin[管理员 PC 后台]

    Owner --> Gateway[REST API / JWT]
    Staff --> Gateway
    Admin --> Gateway

    Gateway --> Service[Spring Boot 业务服务层]
    Service --> Security[Spring Security / RBAC]
    Service --> Data[JPA / MySQL-H2]
    Service --> Pay[微信/支付宝沙箱适配层]
    Service --> Storage[云存储上传策略服务]
```

## 3. 模块划分

- 用户与权限：登录、JWT 签发、角色识别、接口鉴权
- 房产与住户：楼栋、单元、房号、业主、家庭成员、租户档案
- 费用与账单：账单生成、欠费统计、在线缴费、退款处理
- 工单中心：报事报修、投诉建议、受理派单、处理反馈、评价归档
- 巡检管理：设备巡检任务、执行状态、结果记录
- 公告中心：公告发布、有效期控制、阅读统计
- 数据看板：收缴率、工单分布、满意度、员工绩效

## 4. 三端职责

- 业主端：查看公告、缴费、提交工单、查看处理进度
- 员工端：受理工单、处理派单、执行巡检、查看内部公告
- 管理端：管理基础数据、配置收费、发布公告、查看经营分析

## 5. 部署建议

- 开发环境：后端 H2，前端本地 Vite / uni-app
- 测试环境：MySQL + Redis + OSS / COS + 支付沙箱
- 生产环境：Nginx 统一反向代理，HTTPS，全链路日志与审计
