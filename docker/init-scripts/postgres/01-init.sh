#!/bin/bash
set -e

# PostgreSQL 初始化脚本
# 此脚本在 PostgreSQL 容器首次启动时执行

psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname "$POSTGRES_DB" <<-EOSQL
    -- 创建扩展
    CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
    CREATE EXTENSION IF NOT EXISTS "pg_trgm";

    -- 创建更新时间触发器函数
    CREATE OR REPLACE FUNCTION update_updated_at_column()
    RETURNS TRIGGER AS \$\$
    BEGIN
        NEW.updated_at = CURRENT_TIMESTAMP;
        RETURN NEW;
    END;
    \$\$ language 'plpgsql';

    -- 输出初始化完成信息
    DO \$\$ BEGIN
        RAISE NOTICE 'PostgreSQL initialization completed successfully';
    END; \$\$;
EOSQL
