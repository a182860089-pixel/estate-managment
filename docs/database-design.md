# 数据库设计

## 1. 核心实体

- `community_user`：平台用户
- `property_unit`：房产单元
- `resident_profile`：住户档案
- `bill`：账单
- `payment_record`：支付记录
- `work_order`：工单
- `inspection_task`：巡检任务
- `notice`：公告

## 2. ER 模型

```mermaid
erDiagram
    COMMUNITY_USER {
        bigint id PK
        string username
        string password
        string display_name
        string role
        string linked_property_code
    }

    PROPERTY_UNIT {
        bigint id PK
        string property_code
        string building_name
        string unit_no
        string room_no
        decimal area
        string owner_name
        string status
    }

    RESIDENT_PROFILE {
        bigint id PK
        string property_code
        string resident_name
        string resident_type
        date move_in_date
        date move_out_date
    }

    BILL {
        bigint id PK
        string bill_no
        string property_code
        string category
        decimal amount
        date due_date
        string status
    }

    PAYMENT_RECORD {
        bigint id PK
        string payment_no
        string bill_no
        decimal amount
        string channel
        string status
    }

    WORK_ORDER {
        bigint id PK
        string order_no
        string property_code
        string type
        string status
        string assignee_name
        int satisfaction_score
    }

    INSPECTION_TASK {
        bigint id PK
        string task_no
        string task_name
        string device_name
        string inspector_name
        string status
    }

    NOTICE {
        bigint id PK
        string title
        string publisher_name
        string target_role
        datetime publish_at
        datetime expire_at
    }

    PROPERTY_UNIT ||--o{ RESIDENT_PROFILE : contains
    PROPERTY_UNIT ||--o{ BILL : generates
    PROPERTY_UNIT ||--o{ WORK_ORDER : creates
    BILL ||--o{ PAYMENT_RECORD : pays
```

## 3. 设计说明

- 当前代码实现中，大部分业务以 `property_code` 作为跨表业务主键，便于前后端快速联调。
- 若进入生产阶段，建议把 `bill`、`resident_profile`、`work_order` 与 `property_unit` 改造为真实外键关联。
- 建议补充的表：收费项目配置表、工单附件表、公告阅读记录表、巡检计划表、角色权限表、操作日志表。
