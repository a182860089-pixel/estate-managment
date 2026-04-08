# 统一接口规范

## 1. 响应格式

```json
{
  "success": true,
  "message": "操作成功",
  "data": {},
  "timestamp": "2026-03-26T10:00:00"
}
```

## 2. 认证方式

- 登录接口：`POST /api/auth/login`
- 鉴权方式：`Authorization: Bearer <token>`

## 3. 核心接口

### 认证与用户

- `POST /api/auth/login`
- `GET /api/auth/me`

### 管理员端

- `GET /api/admin/dashboard/overview`
- `GET /api/admin/properties`
- `GET /api/admin/residents`
- `GET /api/admin/bills`
- `POST /api/admin/bills/{billId}/refund`
- `GET /api/admin/notices`
- `POST /api/admin/notices`

### 员工端

- `GET /api/staff/work-orders`
- `PATCH /api/staff/work-orders/{id}/status`
- `GET /api/staff/inspections`

### 业主端

- `GET /api/owner/home`
- `GET /api/owner/bills`
- `POST /api/owner/bills/{billId}/pay`
- `GET /api/owner/work-orders`
- `POST /api/owner/work-orders`

### 公共能力

- `GET /api/common/notices`
- `GET /api/common/upload/policy`

## 4. 示例

### 登录请求

```json
{
  "username": "admin",
  "password": "admin123"
}
```

### 工单创建请求

```json
{
  "type": "REPAIR",
  "title": "厨房水管渗漏",
  "description": "水槽下方有轻微渗漏，希望尽快安排处理。",
  "contactPhone": "13800000003",
  "priority": "HIGH",
  "attachments": ["repair/leak-1.jpg"]
}
```
