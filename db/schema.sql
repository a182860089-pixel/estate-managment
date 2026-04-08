CREATE DATABASE IF NOT EXISTS smart_community
DEFAULT CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE smart_community;

CREATE TABLE community_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(64) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    display_name VARCHAR(64) NOT NULL,
    phone VARCHAR(32),
    role VARCHAR(16) NOT NULL,
    enabled BIT NOT NULL,
    approval_status VARCHAR(16),
    approval_remark VARCHAR(255),
    reviewed_by VARCHAR(64),
    reviewed_at DATETIME,
    linked_property_code VARCHAR(32),
    department VARCHAR(64),
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL
);

CREATE TABLE property_unit (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    property_code VARCHAR(32) NOT NULL UNIQUE,
    building_name VARCHAR(32) NOT NULL,
    unit_no VARCHAR(16) NOT NULL,
    room_no VARCHAR(16) NOT NULL,
    area DECIMAL(10,2) NOT NULL,
    owner_name VARCHAR(64) NOT NULL,
    owner_phone VARCHAR(32),
    status VARCHAR(16) NOT NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL
);

CREATE TABLE resident_profile (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    property_code VARCHAR(32) NOT NULL,
    resident_name VARCHAR(64) NOT NULL,
    phone VARCHAR(32),
    resident_type VARCHAR(16) NOT NULL,
    move_in_date DATE,
    move_out_date DATE,
    emergency_contact VARCHAR(64),
    emergency_phone VARCHAR(32),
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL
);

CREATE TABLE bill (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    bill_no VARCHAR(32) NOT NULL UNIQUE,
    property_code VARCHAR(32) NOT NULL,
    payer_name VARCHAR(64) NOT NULL,
    category VARCHAR(32) NOT NULL,
    amount DECIMAL(12,2) NOT NULL,
    due_date DATE NOT NULL,
    status VARCHAR(16) NOT NULL,
    payment_channel VARCHAR(16),
    paid_at DATETIME,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL
);

CREATE TABLE charge_item (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    item_code VARCHAR(32) NOT NULL UNIQUE,
    item_name VARCHAR(64) NOT NULL,
    category VARCHAR(32) NOT NULL,
    default_amount DECIMAL(12,2) NOT NULL,
    active BIT NOT NULL,
    target_property_status VARCHAR(16),
    description VARCHAR(255),
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL
);

CREATE TABLE payment_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    payment_no VARCHAR(32) NOT NULL UNIQUE,
    bill_no VARCHAR(32) NOT NULL,
    amount DECIMAL(12,2) NOT NULL,
    channel VARCHAR(16) NOT NULL,
    status VARCHAR(16) NOT NULL,
    third_trade_no VARCHAR(64),
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL
);

CREATE TABLE work_order (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_no VARCHAR(32) NOT NULL UNIQUE,
    property_code VARCHAR(32) NOT NULL,
    type VARCHAR(16) NOT NULL,
    title VARCHAR(128) NOT NULL,
    description VARCHAR(1000) NOT NULL,
    reporter_name VARCHAR(64) NOT NULL,
    reporter_username VARCHAR(64),
    assignee_name VARCHAR(64),
    contact_phone VARCHAR(32),
    attachments VARCHAR(1000),
    status VARCHAR(16) NOT NULL,
    priority VARCHAR(16) NOT NULL,
    accepted_at DATETIME,
    completed_at DATETIME,
    satisfaction_score INT,
    feedback VARCHAR(500),
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL
);

CREATE TABLE work_order_attachment (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    work_order_id BIGINT NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    file_url VARCHAR(500) NOT NULL,
    uploader_name VARCHAR(64) NOT NULL,
    uploader_role VARCHAR(16) NOT NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL
);

CREATE TABLE work_order_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    work_order_id BIGINT NOT NULL,
    action VARCHAR(32) NOT NULL,
    operator_name VARCHAR(64) NOT NULL,
    operator_role VARCHAR(16) NOT NULL,
    status_before VARCHAR(16),
    status_after VARCHAR(16),
    remark VARCHAR(500),
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL
);

CREATE TABLE inspection_task (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    task_no VARCHAR(32) NOT NULL UNIQUE,
    task_name VARCHAR(128) NOT NULL,
    device_name VARCHAR(128) NOT NULL,
    location VARCHAR(128) NOT NULL,
    inspector_name VARCHAR(64) NOT NULL,
    status VARCHAR(16) NOT NULL,
    scheduled_at DATETIME,
    completed_at DATETIME,
    result VARCHAR(255),
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL
);

CREATE TABLE notice (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(128) NOT NULL,
    content VARCHAR(4000) NOT NULL,
    publisher_name VARCHAR(64) NOT NULL,
    publish_at DATETIME,
    expire_at DATETIME,
    pinned BIT NOT NULL,
    read_count INT NOT NULL,
    target_role VARCHAR(16) NOT NULL,
    attachment_url VARCHAR(255),
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL
);

CREATE TABLE notice_read_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    notice_id BIGINT NOT NULL,
    username VARCHAR(64) NOT NULL,
    user_role VARCHAR(16) NOT NULL,
    read_at DATETIME NOT NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL
);
