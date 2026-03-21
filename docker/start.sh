#!/bin/bash
# Docker Compose 快速启动脚本

set -e

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# 日志函数
log_info() {
    echo -e "${BLUE}[INFO]${NC} $1"
}

log_success() {
    echo -e "${GREEN}[SUCCESS]${NC} $1"
}

log_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

log_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# 检查 Docker 是否安装
check_docker() {
    if ! command -v docker &> /dev/null; then
        log_error "Docker 未安装，请先安装 Docker"
        exit 1
    fi

    if ! command -v docker-compose &> /dev/null && ! docker compose version &> /dev/null; then
        log_error "Docker Compose 未安装，请先安装 Docker Compose"
        exit 1
    fi

    log_success "Docker 环境检查通过"
}

# 检查 .env 文件
check_env() {
    if [ ! -f .env ]; then
        log_warning ".env 文件不存在，正在从模板创建..."
        cp .env.example .env
        log_success ".env 文件已创建，请根据需要修改配置"
    fi
}

# 启动服务
start_services() {
    log_info "启动 Docker Compose 服务..."

    # 使用开发环境配置
    docker-compose -f docker-compose.yml -f docker-compose.dev.yml up -d

    log_success "服务启动完成"
    log_info "等待服务健康检查..."

    # 等待服务健康
    sleep 10

    # 显示服务状态
    docker-compose -f docker-compose.yml -f docker-compose.dev.yml ps
}

# 停止服务
stop_services() {
    log_info "停止 Docker Compose 服务..."
    docker-compose -f docker-compose.yml -f docker-compose.dev.yml down
    log_success "服务已停止"
}

# 重启服务
restart_services() {
    stop_services
    start_services
}

# 查看日志
view_logs() {
    local service=$1
    if [ -z "$service" ]; then
        docker-compose -f docker-compose.yml -f docker-compose.dev.yml logs -f
    else
        docker-compose -f docker-compose.yml -f docker-compose.dev.yml logs -f "$service"
    fi
}

# 清理数据
clean_data() {
    log_warning "此操作将删除所有数据卷，是否继续？(y/N)"
    read -r response
    if [[ "$response" =~ ^[Yy]$ ]]; then
        docker-compose -f docker-compose.yml -f docker-compose.dev.yml down -v
        log_success "数据已清理"
    else
        log_info "操作已取消"
    fi
}

# 显示帮助
show_help() {
    cat << EOF
Docker Compose 快速启动脚本

使用方法:
    $0 [命令] [选项]

命令:
    start       启动所有服务
    stop        停止所有服务
    restart     重启所有服务
    logs [服务]  查看日志（可选指定服务名称）
    status      查看服务状态
    clean       清理所有数据（包括数据卷）
    help        显示此帮助信息

服务名称:
    postgres    PostgreSQL 数据库
    redis       Redis 缓存
    rabbitmq    RabbitMQ 消息队列
    minio       MinIO 对象存储
    meilisearch Meilisearch 搜索引擎
    backend     后端服务（仅开发环境）
    ai-service  AI 服务（仅开发环境）

示例:
    $0 start                # 启动所有服务
    $0 logs postgres        # 查看 PostgreSQL 日志
    $0 stop                 # 停止所有服务

访问地址:
    PostgreSQL:     localhost:5432
    Redis:          localhost:6379
    RabbitMQ:       localhost:15672 (管理界面)
    MinIO:          localhost:9001 (控制台)
    Meilisearch:    localhost:7700
    Backend API:    localhost:8080 (仅开发环境)
    AI Service:     localhost:8000 (仅开发环境)

默认凭据:
    PostgreSQL:
        用户名: item_manager
        密码: item_manager_dev_password
        数据库: item_manager

    RabbitMQ:
        用户名: item_manager
        密码: item_manager_dev_password

    MinIO:
        用户名: minioadmin
        密码: minioadmin_dev_password

    Meilisearch:
        API Key: item_manager_meili_master_key_dev

EOF
}

# 查看服务状态
show_status() {
    docker-compose -f docker-compose.yml -f docker-compose.dev.yml ps
}

# 主函数
main() {
    cd "$(dirname "$0")"

    local command=${1:-help}

    case $command in
        start)
            check_docker
            check_env
            start_services
            ;;
        stop)
            stop_services
            ;;
        restart)
            check_docker
            stop_services
            start_services
            ;;
        logs)
            view_logs "$2"
            ;;
        status)
            show_status
            ;;
        clean)
            clean_data
            ;;
        help|--help|-h)
            show_help
            ;;
        *)
            log_error "未知命令: $command"
            show_help
            exit 1
            ;;
    esac
}

main "$@"
