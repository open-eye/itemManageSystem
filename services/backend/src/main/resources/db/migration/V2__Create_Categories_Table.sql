-- V2__Create_Categories_Table.sql
-- 创建分类表

CREATE TABLE categories (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    name VARCHAR(50) NOT NULL,
    is_system BOOLEAN NOT NULL DEFAULT false,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_categories_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT chk_name_not_empty CHECK (LENGTH(TRIM(name)) > 0)
);

-- 创建唯一索引：同一用户的类别名称唯一（不区分大小写），仅对非系统类别生效
CREATE UNIQUE INDEX idx_category_name_user_unique ON categories(LOWER(name), user_id) WHERE is_system = false;

-- 创建索引
CREATE INDEX idx_categories_user ON categories(user_id);
CREATE INDEX idx_categories_system ON categories(is_system);

-- 创建更新时间触发器
CREATE TRIGGER update_categories_updated_at BEFORE UPDATE ON categories
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE categories IS '物品分类表';
COMMENT ON COLUMN categories.id IS '分类ID';
COMMENT ON COLUMN categories.user_id IS '所属用户ID';
COMMENT ON COLUMN categories.name IS '分类名称（最大50字符，同一用户范围内唯一）';
COMMENT ON COLUMN categories.is_system IS '是否为系统预设分类（系统分类不可删除）';
COMMENT ON COLUMN categories.created_at IS '创建时间';
COMMENT ON COLUMN categories.updated_at IS '更新时间';

-- 插入系统预设分类（示例）
-- 注意：实际应该根据用户需求在业务逻辑中创建
-- INSERT INTO categories (user_id, name, is_system) VALUES
-- (0, '食品', true),
-- (0, '日用品', true),
-- (0, '电子产品', true);
