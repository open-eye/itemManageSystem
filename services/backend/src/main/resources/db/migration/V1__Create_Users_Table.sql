-- V1__Create_Users_Table.sql
-- 创建用户表

CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    phone_number VARCHAR(20) NOT NULL UNIQUE,
    nickname VARCHAR(50),
    avatar_url VARCHAR(500),
    reminder_advance_days INTEGER NOT NULL DEFAULT 7,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    scheduled_deletion_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_reminder_days_range CHECK (reminder_advance_days >= 1 AND reminder_advance_days <= 30),
    CONSTRAINT chk_status_valid CHECK (status IN ('ACTIVE', 'INACTIVE', 'PENDING_DELETION', 'DELETED'))
);

-- 创建索引
CREATE INDEX idx_users_phone ON users(phone_number);
CREATE INDEX idx_users_status ON users(status);
CREATE INDEX idx_users_deletion ON users(scheduled_deletion_at) WHERE scheduled_deletion_at IS NOT NULL;

-- 创建更新时间触发器
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

CREATE TRIGGER update_users_updated_at BEFORE UPDATE ON users
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE users IS '用户表';
COMMENT ON COLUMN users.id IS '用户ID';
COMMENT ON COLUMN users.phone_number IS '手机号码（唯一）';
COMMENT ON COLUMN users.nickname IS '用户昵称';
COMMENT ON COLUMN users.avatar_url IS '头像URL';
COMMENT ON COLUMN users.reminder_advance_days IS '默认提前提醒天数（1-30天）';
COMMENT ON COLUMN users.status IS '用户状态：ACTIVE-活跃, INACTIVE-非活跃, PENDING_DELETION-待删除, DELETED-已删除';
COMMENT ON COLUMN users.scheduled_deletion_at IS '计划删除时间（30天保留期后）';
COMMENT ON COLUMN users.created_at IS '创建时间';
COMMENT ON COLUMN users.updated_at IS '更新时间';
