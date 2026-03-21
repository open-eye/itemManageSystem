-- V3__Create_Items_Table.sql
-- 创建物品表（核心表）

CREATE TABLE items (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    category_id BIGINT,
    name VARCHAR(100) NOT NULL,
    quantity INTEGER NOT NULL DEFAULT 1,
    purchase_date DATE NOT NULL,
    expiration_date DATE,
    image_url VARCHAR(500),
    notes VARCHAR(500),
    reminder_enabled BOOLEAN NOT NULL DEFAULT true,
    status VARCHAR(20) NOT NULL DEFAULT 'NORMAL',
    version INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    -- 外键约束
    CONSTRAINT fk_items_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_items_category FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE SET NULL,

    -- CHECK 约束：数量范围（1-999999）
    CONSTRAINT chk_items_quantity_range CHECK (quantity >= 1 AND quantity <= 999999),

    -- CHECK 约束：过期日期必须晚于或等于购买日期
    CONSTRAINT chk_items_dates_valid CHECK (expiration_date IS NULL OR expiration_date >= purchase_date),

    -- CHECK 约束：版本号必须非负
    CONSTRAINT chk_items_version_positive CHECK (version >= 0),

    -- CHECK 约束：状态必须有效
    CONSTRAINT chk_items_status_valid CHECK (status IN ('NORMAL', 'EXPIRING_SOON', 'EXPIRED')),

    -- CHECK 约束：名称不能为空字符串（去除空白后）
    CONSTRAINT chk_items_name_not_empty CHECK (LENGTH(TRIM(name)) > 0)
);

-- 创建索引
CREATE INDEX idx_items_user_updated ON items(user_id, updated_at DESC);
CREATE INDEX idx_items_user_category ON items(user_id, category_id);
CREATE INDEX idx_items_user_status ON items(user_id, status);
CREATE INDEX idx_items_expiration ON items(expiration_date) WHERE expiration_date IS NOT NULL;
CREATE INDEX idx_items_user_created ON items(user_id, created_at DESC);

-- 创建全文搜索索引（用于关键词搜索）
CREATE INDEX idx_items_name_search ON items USING gin(to_tsvector('simple', name));

-- 创建更新时间触发器
CREATE TRIGGER update_items_updated_at BEFORE UPDATE ON items
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE items IS '物品表';
COMMENT ON COLUMN items.id IS '物品ID';
COMMENT ON COLUMN items.user_id IS '所属用户ID';
COMMENT ON COLUMN items.category_id IS '所属分类ID（可空，分类删除时设为NULL）';
COMMENT ON COLUMN items.name IS '物品名称（必填，最大100字符，支持UTF-8和Emoji）';
COMMENT ON COLUMN items.quantity IS '数量（必填，1-999999）';
COMMENT ON COLUMN items.purchase_date IS '购买日期（必填，ISO 8601格式）';
COMMENT ON COLUMN items.expiration_date IS '过期日期（选填，必须>=购买日期）';
COMMENT ON COLUMN items.image_url IS '图片URL（选填，最大500字符）';
COMMENT ON COLUMN items.notes IS '备注（选填，最大500字符）';
COMMENT ON COLUMN items.reminder_enabled IS '提醒开关（默认开启）';
COMMENT ON COLUMN items.status IS '物品状态：NORMAL-正常, EXPIRING_SOON-即将过期, EXPIRED-已过期';
COMMENT ON COLUMN items.version IS '版本号（乐观锁，每次更新自动+1）';
COMMENT ON COLUMN items.created_at IS '创建时间';
COMMENT ON COLUMN items.updated_at IS '更新时间';
