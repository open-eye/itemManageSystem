-- V4__Create_Reminders_Table.sql
-- 创建提醒记录表

CREATE TABLE reminders (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    item_id BIGINT NOT NULL,
    reminder_type VARCHAR(20) NOT NULL,
    reminder_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    sent_at TIMESTAMP,
    failed_at TIMESTAMP,
    failure_reason VARCHAR(500),
    retry_count INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    -- 外键约束
    CONSTRAINT fk_reminders_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_reminders_item FOREIGN KEY (item_id) REFERENCES items(id) ON DELETE CASCADE,

    -- CHECK 约束：提醒类型必须有效
    CONSTRAINT chk_reminders_type_valid CHECK (reminder_type IN ('EXPIRATION_WARNING', 'EXPIRED')),

    -- CHECK 约束：状态必须有效
    CONSTRAINT chk_reminders_status_valid CHECK (status IN ('PENDING', 'SENT', 'FAILED', 'CANCELLED')),

    -- CHECK 约束：重试次数必须非负
    CONSTRAINT chk_reminders_retry_non_negative CHECK (retry_count >= 0)
);

-- 创建索引
CREATE INDEX idx_reminders_user ON reminders(user_id);
CREATE INDEX idx_reminders_item ON reminders(item_id);
CREATE INDEX idx_reminders_status ON reminders(status);
CREATE INDEX idx_reminders_date ON reminders(reminder_date);
CREATE INDEX idx_reminders_pending ON reminders(reminder_date, status) WHERE status = 'PENDING';

-- 创建更新时间触发器
CREATE TRIGGER update_reminders_updated_at BEFORE UPDATE ON reminders
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE reminders IS '提醒记录表';
COMMENT ON COLUMN reminders.id IS '提醒ID';
COMMENT ON COLUMN reminders.user_id IS '用户ID';
COMMENT ON COLUMN reminders.item_id IS '物品ID';
COMMENT ON COLUMN reminders.reminder_type IS '提醒类型：EXPIRATION_WARNING-即将过期提醒, EXPIRED-已过期提醒';
COMMENT ON COLUMN reminders.reminder_date IS '提醒日期';
COMMENT ON COLUMN reminders.status IS '状态：PENDING-待发送, SENT-已发送, FAILED-发送失败, CANCELLED-已取消';
COMMENT ON COLUMN reminders.sent_at IS '实际发送时间';
COMMENT ON COLUMN reminders.failed_at IS '失败时间';
COMMENT ON COLUMN reminders.failure_reason IS '失败原因';
COMMENT ON COLUMN reminders.retry_count IS '重试次数';
COMMENT ON COLUMN reminders.created_at IS '创建时间';
COMMENT ON COLUMN reminders.updated_at IS '更新时间';
