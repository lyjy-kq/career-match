@echo off
REM 简历匹配系统部署脚本 (Windows)
REM 使用方法: deploy.bat [选项]

setlocal enabledelayedexpansion

REM 颜色定义（使用 echo 替代）
set "INFO=[INFO]"
set "WARN=[WARN]"
set "ERROR=[ERROR]"

echo ==========================================
echo   简历匹配系统 - 部署脚本 (Windows)
echo ==========================================
echo.

REM 解析参数
set BUILD_ONLY=0
set NO_CACHE=0

:parse_args
if "%~1"=="" goto end_parse_args
if /i "%~1"=="--build-only" set BUILD_ONLY=1
if /i "%~1"=="--no-cache" set NO_CACHE=1
if /i "%~1"=="--help" goto show_help
shift
goto parse_args
:end_parse_args

REM 检查依赖
echo %INFO% 检查系统依赖...

where java >nul 2>&1
if %errorlevel% neq 0 (
    echo %ERROR% Java 未安装，请先安装 Java 17+
    exit /b 1
)

where docker >nul 2>&1
if %errorlevel% neq 0 (
    echo %ERROR% Docker 未安装，请先安装 Docker Desktop
    exit /b 1
)

where node >nul 2>&1
if %errorlevel% neq 0 (
    echo %ERROR% Node.js 未安装，请先安装 Node.js 18+
    exit /b 1
)

where pnpm >nul 2>&1
if %errorlevel% neq 0 (
    echo %WARN% pnpm 未安装，正在安装...
    call npm install -g pnpm
)

echo %INFO% 系统依赖检查完成
echo.

REM 清理构建产物
if %NO_CACHE%==1 (
    echo %INFO% 清理旧的构建产物...
    if exist work-serve\target rmdir /s /q work-serve\target
    if exist work-web\dist rmdir /s /q work-web\dist
    echo %INFO% 清理完成
    echo.
)

REM 构建后端
echo %INFO% 开始构建后端...
cd work-serve

if exist mvnw.cmd (
    call mvnw.cmd clean package -DskipTests
) else (
    call mvn clean package -DskipTests
)

if %errorlevel% neq 0 (
    echo %ERROR% 后端构建失败
    cd ..
    exit /b 1
)

cd ..

REM 检查 JAR 文件
dir work-serve\target\*.jar >nul 2>&1
if %errorlevel% neq 0 (
    echo %ERROR% 后端构建失败，未找到 JAR 文件
    exit /b 1
)
echo %INFO% 后端构建成功
echo.

REM 构建前端
echo %INFO% 开始构建前端...
cd work-web

if not exist node_modules (
    echo %INFO% 安装前端依赖...
    call pnpm install
)

call pnpm build

if %errorlevel% neq 0 (
    echo %ERROR% 前端构建失败
    cd ..
    exit /b 1
)

cd ..

if not exist work-web\dist (
    echo %ERROR% 前端构建失败，未找到 dist 目录
    exit /b 1
)
echo %INFO% 前端构建成功
echo.

echo %INFO% 所有构建完成
echo.

REM 如果只构建不运行
if %BUILD_ONLY%==1 (
    echo %INFO% 仅构建模式，跳过 Docker 启动
    exit /b 0
)

REM 启动 Docker
echo %INFO% 启动 Docker 服务...

REM 检查 docker compose 命令
docker compose version >nul 2>&1
if %errorlevel%==0 (
    set DOCKER_COMPOSE=docker compose
) else (
    set DOCKER_COMPOSE=docker-compose
)

echo %INFO% 停止旧容器...
call %DOCKER_COMPOSE% down

echo %INFO% 启动新容器...
call %DOCKER_COMPOSE% up -d

if %errorlevel% neq 0 (
    echo %ERROR% Docker 启动失败
    exit /b 1
)

echo %INFO% Docker 服务启动成功
echo.

echo ==========================================
echo   部署完成！
echo ==========================================
echo.

REM 显示服务状态
echo %INFO% 查看服务状态...
call %DOCKER_COMPOSE% ps
echo.

echo %INFO% 服务访问地址:
echo   前端: http://localhost:3000
echo   后端: http://localhost:8080
echo   MySQL: localhost:3306
echo.

set /p SHOW_LOGS="是否查看实时日志？(y/n): "
if /i "!SHOW_LOGS!"=="y" (
    call %DOCKER_COMPOSE% logs -f
)

exit /b 0

:show_help
echo 使用方法: deploy.bat [选项]
echo.
echo 选项:
echo   --build-only    仅构建，不启动 Docker
echo   --no-cache      清理旧构建产物后重新构建
echo   --help          显示此帮助信息
exit /b 0
