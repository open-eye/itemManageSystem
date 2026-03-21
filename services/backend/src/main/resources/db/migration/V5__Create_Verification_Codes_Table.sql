-- V5__Create_Verification_Codes_Table.sql
-- 创建验证码表（用于短信验证码登录）

CREATE TABLE verification_codes (
    id BIGSERIAL PRIMARY KEY,
    phone_number VARCHAR(20) NOT NULL,
    code VARCHAR(6) NOT NULL,
    code_type VARCHAR(20) NOT NULL DEFAULT 'LOGIN',
    expires_at TIMESTAMP NOT NULL,
    used_at TIMESTAMP,
    ip_address VARCHAR(45),
    user_agent TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    -- CHECK 约束：验证码类型必须有效
    CONSTRAINT chk_code_type_valid CHECK (code_type IN ('LOGIN', 'REGISTER', 'RESET_PASSWORD')),

    -- CHECK 约束：验证码必须为6位数字
    CONSTRAINT chk_code_format CHECK (code ~ '^\d{6}$')
);

-- 创建索引
CREATE INDEX idx_verification_codes_phone ON verification_codes(phone_number);
CREATE INDEX idx_verification_codes_expires ON verification_codes(expires_at);
CREATE INDEX idx_verification_codes_phone_type ON verification_codes(phone_number, code_type) WHERE used_at IS NULL;

COMMENT ON TABLE verification_codes IS '验证码表（短信验证码）';
COMMENT ON COLUMN verification_codes.id IS '验证码ID';
COMMENT ON COLUMN verification_codes.phone_number IS '手机号码';
COMMENT ON COLUMN verification_codes.code IS '验证码（6位数字）';
COMMENT ON COLUMN verification_codes.code_type IS '验证码类型：LOGIN-登录, REGISTER-注册, RESET_PASSWORD-重置密码';
COMMENT ON COLUMN verification_codes.expires_at IS '过期时间（通常24小时）';
COMMENT ON COLUMN verification_codes.used_at IS '使用时间（使用后标记）';
COMMENT ON COLUMN verification_codes.ip_address IS '请求IP地址';
COMMENT ON COLUMN verification_codes.user_agent IS '用户代理';
COMMENT ON COLUMN verification_codes.created_at IS '创建时间';
