#!/bin/bash

# 简历匹配系统部署脚本
# 使用方法: ./deploy.sh [选项]
# 选项: --build-only (仅构建不运行), --no-cache (强制重新构建)

set -e  # 遇到错误立即退出

# 颜色输出
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# 日志函数
log_info() {
    echo -e "${GREEN}[INFO]${NC} $1"
}

log_warn() {
    echo -e "${YELLOW}[WARN]${NC} $1"
}

log_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# 检查必要的命令是否存在
check_requirements() {
    log_info "检查系统依赖..."
    
    if ! command -v java &> /dev/null; then
        log_error "Java 未安装，请先安装 Java 17+"
        exit 1
    fi
    
    if ! command -v docker &> /dev/null; then
        log_error "Docker 未安装，请先安装 Docker"
        exit 1
    fi
    
    if ! command -v docker-compose &> /dev/null && ! docker compose version &> /dev/null; then
        log_error "Docker Compose 未安装，请先安装 Docker Compose"
        exit 1
    fi
    
    # 检查 Node.js 和 pnpm
    if ! command -v node &> /dev/null; then
        log_error "Node.js 未安装，请先安装 Node.js 18+"
        exit 1
    fi
    
    if ! command -v pnpm &> /dev/null; then
        log_warn "pnpm 未安装，正在安装..."
        npm install -g pnpm
    fi
    
    log_info "✓ 系统依赖检查完成"
}

# 清理旧的构建产物
clean_build() {
    log_info "清理旧的构建产物..."
    
    # 清理后端
    if [ -d "work-serve/target" ]; then
        rm -rf work-serve/target
        log_info "✓ 已清理后端构建产物"
    fi
    
    # 清理前端
    if [ -d "work-web/dist" ]; then
        rm -rf work-web/dist
        log_info "✓ 已清理前端构建产物"
    fi
}

# 构建后端
build_backend() {
    log_info "开始构建后端..."
    
    cd work-serve
    
    # 检查是否有 mvnw
    if [ -f "./mvnw" ]; then
        chmod +x ./mvnw
        ./mvnw clean package -DskipTests
    else
        mvn clean package -DskipTests
    fi
    
    cd ..
    
    # 检查 JAR 文件是否生成
    if ls work-serve/target/*.jar 1> /dev/null 2>&1; then
        log_info "✓ 后端构建成功"
    else
        log_error "后端构建失败，未找到 JAR 文件"
        exit 1
    fi
}

# 构建前端
build_frontend() {
    log_info "开始构建前端..."
    
    cd work-web
    
    # 安装依赖
    if [ ! -d "node_modules" ]; then
        log_info "安装前端依赖..."
        pnpm install
    fi
    
    # 构建
    pnpm build
    
    cd ..
    
    # 检查 dist 目录是否生成
    if [ -d "work-web/dist" ]; then
        log_info "✓ 前端构建成功"
    else
        log_error "前端构建失败，未找到 dist 目录"
        exit 1
    fi
}

# 启动 Docker 服务
start_docker() {
    log_info "启动 Docker 服务..."
    
    # 检查是否使用 docker compose 或 docker-compose
    if docker compose version &> /dev/null; then
        DOCKER_COMPOSE="docker compose"
    else
        DOCKER_COMPOSE="docker-compose"
    fi
    
    # 停止旧容器
    log_info "停止旧容器..."
    $DOCKER_COMPOSE down
    
    # 启动新容器
    log_info "启动新容器..."
    $DOCKER_COMPOSE up -d
    
    log_info "✓ Docker 服务启动成功"
}

# 查看服务状态
check_status() {
    log_info "查看服务状态..."
    
    if docker compose version &> /dev/null; then
        docker compose ps
    else
        docker-compose ps
    fi
    
    echo ""
    log_info "服务访问地址:"
    log_info "  前端: http://localhost:3000"
    log_info "  后端: http://localhost:8080"
    log_info "  MySQL: localhost:3306"
}

# 查看日志
show_logs() {
    log_info "查看服务日志 (Ctrl+C 退出)..."
    
    if docker compose version &> /dev/null; then
        docker compose logs -f
    else
        docker-compose logs -f
    fi
}

# 主函数
main() {
    log_info "=========================================="
    log_info "  简历匹配系统 - 部署脚本"
    log_info "=========================================="
    echo ""
    
    # 解析参数
    BUILD_ONLY=false
    NO_CACHE=false
    
    for arg in "$@"; do
        case $arg in
            --build-only)
                BUILD_ONLY=true
                ;;
            --no-cache)
                NO_CACHE=true
                ;;
            --help)
                echo "使用方法: ./deploy.sh [选项]"
                echo ""
                echo "选项:"
                echo "  --build-only    仅构建，不启动 Docker"
                echo "  --no-cache      清理旧构建产物后重新构建"
                echo "  --help          显示此帮助信息"
                exit 0
                ;;
        esac
    done
    
    # 执行检查
    check_requirements
    
    # 如果指定了 --no-cache，先清理
    if [ "$NO_CACHE" = true ]; then
        clean_build
    fi
    
    # 构建项目
    build_backend
    build_frontend
    
    log_info "✓ 所有构建完成"
    echo ""
    
    # 如果只构建不运行
    if [ "$BUILD_ONLY" = true ]; then
        log_info "仅构建模式，跳过 Docker 启动"
        exit 0
    fi
    
    # 启动 Docker
    start_docker
    
    echo ""
    log_info "=========================================="
    log_info "  部署完成！"
    log_info "=========================================="
    echo ""
    
    # 显示状态
    check_status
    
    echo ""
    read -p "是否查看实时日志？(y/n) " -n 1 -r
    echo ""
    if [[ $REPLY =~ ^[Yy]$ ]]; then
        show_logs
    fi
}

# 执行主函数
main "$@"
