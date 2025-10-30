#!/bin/bash

# WHU-Career_match 项目测试脚本
# 作者: 测试团队
# 日期: 2024

set -e  # 遇到错误立即退出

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

# 测试结果统计
TOTAL_TESTS=0
PASSED_TESTS=0
FAILED_TESTS=0

# 检查依赖
check_dependencies() {
    log_info "检查测试依赖..."
    
    # 检查Java
    if ! command -v java &> /dev/null; then
        log_error "Java未安装，请先安装JDK 17+"
        exit 1
    fi
    
    # 检查Maven
    if ! command -v mvn &> /dev/null; then
        log_error "Maven未安装，请先安装Maven"
        exit 1
    fi
    
    # 检查Node.js
    if ! command -v node &> /dev/null; then
        log_error "Node.js未安装，请先安装Node.js 16+"
        exit 1
    fi
    
    # 检查MySQL
    if ! command -v mysql &> /dev/null; then
        log_warning "MySQL客户端未安装，某些测试可能失败"
    fi
    
    # 检查Redis
    if ! command -v redis-cli &> /dev/null; then
        log_warning "Redis客户端未安装，某些测试可能失败"
    fi
    
    log_success "依赖检查完成"
}

# 启动测试数据库
start_test_database() {
    log_info "启动测试数据库..."
    
    # 这里可以启动Docker容器或本地数据库
    # 示例：docker run -d --name test-mysql -e MYSQL_ROOT_PASSWORD=test -p 3307:3306 mysql:8.0
    
    log_success "测试数据库已启动"
}

# 运行后端单元测试
run_backend_unit_tests() {
    log_info "运行后端单元测试..."
    
    cd web+serve+sql/work-serve
    
    # 运行测试
    if mvn test -Dspring.profiles.active=test; then
        log_success "后端单元测试通过"
        PASSED_TESTS=$((PASSED_TESTS + 1))
    else
        log_error "后端单元测试失败"
        FAILED_TESTS=$((FAILED_TESTS + 1))
    fi
    
    TOTAL_TESTS=$((TOTAL_TESTS + 1))
    cd ../..
}

# 运行后端集成测试
run_backend_integration_tests() {
    log_info "运行后端集成测试..."
    
    cd web+serve+sql/work-serve
    
    # 运行集成测试
    if mvn test -Dtest=*IntegrationTest -Dspring.profiles.active=test; then
        log_success "后端集成测试通过"
        PASSED_TESTS=$((PASSED_TESTS + 1))
    else
        log_error "后端集成测试失败"
        FAILED_TESTS=$((FAILED_TESTS + 1))
    fi
    
    TOTAL_TESTS=$((TOTAL_TESTS + 1))
    cd ../..
}

# 运行API测试
run_api_tests() {
    log_info "运行API测试..."
    
    cd web+serve+sql
    
    # 检查后端服务是否运行
    if ! curl -s http://localhost:8080/actuator/health > /dev/null; then
        log_warning "后端服务未运行，跳过API测试"
        log_info "请先启动后端服务：cd work-serve && mvn spring-boot:run"
        return
    fi
    
    # 运行API测试
    if node api_test.js; then
        log_success "API测试通过"
        PASSED_TESTS=$((PASSED_TESTS + 1))
    else
        log_error "API测试失败"
        FAILED_TESTS=$((FAILED_TESTS + 1))
    fi
    
    TOTAL_TESTS=$((TOTAL_TESTS + 1))
    cd ..
}

# 运行前端单元测试
run_frontend_unit_tests() {
    log_info "运行前端单元测试..."
    
    cd web+serve+sql/work-web
    
    # 安装依赖
    if ! npm install; then
        log_error "前端依赖安装失败"
        FAILED_TESTS=$((FAILED_TESTS + 1))
        TOTAL_TESTS=$((TOTAL_TESTS + 1))
        cd ../..
        return
    fi
    
    # 运行测试
    if npm run test; then
        log_success "前端单元测试通过"
        PASSED_TESTS=$((PASSED_TESTS + 1))
    else
        log_error "前端单元测试失败"
        FAILED_TESTS=$((FAILED_TESTS + 1))
    fi
    
    TOTAL_TESTS=$((TOTAL_TESTS + 1))
    cd ../..
}

# 运行前端E2E测试
run_frontend_e2e_tests() {
    log_info "运行前端E2E测试..."
    
    cd web+serve+sql/work-web
    
    # 检查前端服务是否运行
    if ! curl -s http://localhost:5173 > /dev/null; then
        log_warning "前端服务未运行，跳过E2E测试"
        log_info "请先启动前端服务：npm run dev"
        return
    fi
    
    # 运行E2E测试
    if npm run test:e2e; then
        log_success "前端E2E测试通过"
        PASSED_TESTS=$((PASSED_TESTS + 1))
    else
        log_error "前端E2E测试失败"
        FAILED_TESTS=$((FAILED_TESTS + 1))
    fi
    
    TOTAL_TESTS=$((TOTAL_TESTS + 1))
    cd ../..
}

# 生成测试报告
generate_test_report() {
    log_info "生成测试报告..."
    
    local success_rate=0
    if [ $TOTAL_TESTS -gt 0 ]; then
        success_rate=$(echo "scale=1; $PASSED_TESTS * 100 / $TOTAL_TESTS" | bc)
    fi
    
    echo ""
    echo "=========================================="
    echo "          测试报告"
    echo "=========================================="
    echo "总测试数: $TOTAL_TESTS"
    echo -e "通过: ${GREEN}$PASSED_TESTS${NC}"
    echo -e "失败: ${RED}$FAILED_TESTS${NC}"
    echo "成功率: ${success_rate}%"
    echo "=========================================="
    
    if [ $FAILED_TESTS -eq 0 ]; then
        log_success "🎉 所有测试通过！"
    else
        log_warning "⚠️  部分测试失败，请检查相关功能"
    fi
}

# 清理测试环境
cleanup() {
    log_info "清理测试环境..."
    
    # 停止测试数据库
    # docker stop test-mysql 2>/dev/null || true
    
    log_success "测试环境清理完成"
}

# 主函数
main() {
    echo "🚀 WHU-Career_match 项目测试开始..."
    echo ""
    
    # 检查依赖
    check_dependencies
    
    # 启动测试环境
    start_test_database
    
    # 运行各种测试
    run_backend_unit_tests
    run_backend_integration_tests
    run_api_tests
    run_frontend_unit_tests
    run_frontend_e2e_tests
    
    # 生成报告
    generate_test_report
    
    # 清理环境
    cleanup
    
    # 返回适当的退出码
    if [ $FAILED_TESTS -eq 0 ]; then
        exit 0
    else
        exit 1
    fi
}

# 处理中断信号
trap cleanup EXIT

# 运行主函数
main "$@" 