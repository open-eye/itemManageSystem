#!/bin/bash

# Quartz 表验证脚本

set -e

echo "================================"
echo "验证 Quartz Schema 和表结构"
echo "================================"
echo ""

# 检查 quartz schema 是否存在
echo "1. 检查 quartz schema..."
docker exec item-manager-postgres psql -U item_manager -d item_manager -c "SELECT schema_name FROM information_schema.schemata WHERE schema_name = 'quartz';"

if [ $? -eq 0 ]; then
    echo "✅ quartz schema 存在"
else
    echo "❌ quartz schema 不存在"
    exit 1
fi

echo ""

# 检查 quartz 表是否存在
echo "2. 检查 quartz 表..."
docker exec item-manager-postgres psql -U item_manager -d item_manager -c "SELECT tablename FROM pg_tables WHERE schemaname = 'quartz' ORDER BY tablename;"

if [ $? -eq 0 ]; then
    echo "✅ quartz 表存在"
else
    echo "❌ quartz 表不存在"
    exit 1
fi

echo ""

# 刣除并重新创建 quartz schema（可选，调试用）
# echo "3. 删除并重新创建 quartz schema..."
# docker exec item-manager-postgres psql -U item_manager -d item_manager -c "DROP SCHEMA IF EXISTS quartz CASCADE;"
# echo "✅ quartz schema 已删除"

echo ""

echo "================================"
echo "验证完成"
echo "================================"
