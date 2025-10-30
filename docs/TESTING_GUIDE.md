# WHU-Career_match 测试指南

## 📋 目录

1. [测试概述](#测试概述)
2. [测试环境准备](#测试环境准备)
3. [测试类型](#测试类型)
4. [运行测试](#运行测试)
5. [测试报告](#测试报告)
6. [故障排除](#故障排除)
7. [最佳实践](#最佳实践)

## 🎯 测试概述

WHU-Career_match 是一个基于Spring Boot + Vue.js的职业匹配系统，包含以下测试类型：

- **单元测试**: 测试单个组件和方法的正确性
- **集成测试**: 测试组件间的交互
- **API测试**: 测试REST API接口
- **前端测试**: 测试Vue.js组件和页面
- **E2E测试**: 端到端用户场景测试

## 🛠️ 测试环境准备

### 系统要求

- **Java**: JDK 17+
- **Maven**: 3.6+
- **Node.js**: 16+
- **MySQL**: 8.0+
- **Redis**: 6.0+
- **Git**: 最新版本

### 安装依赖

```bash
# 克隆项目
git clone <repository-url>
cd whu-career_match

# 安装后端依赖
cd web+serve+sql/work-serve
mvn clean install

# 安装前端依赖
cd ../work-web
npm install
```

### 配置测试数据库

1. 创建测试数据库：
```sql
CREATE DATABASE career_test CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

2. 导入测试数据：
```bash
mysql -u root -p career_test < ../career.sql
```

3. 配置测试环境变量：
```bash
# 复制测试配置文件
cp src/test/resources/application-test.properties.example src/test/resources/application-test.properties

# 修改数据库连接信息
vim src/test/resources/application-test.properties
```

## 🧪 测试类型

### 1. 后端单元测试

**位置**: `web+serve+sql/work-serve/src/test/java/`

**特点**:
- 使用JUnit 5和Mockito
- 测试单个服务方法
- 使用H2内存数据库
- 快速执行

**运行命令**:
```bash
cd web+serve+sql/work-serve
mvn test -Dspring.profiles.active=test
```

**示例测试**:
```java
@Test
void testUserRegistration_Success() {
    // Given
    User user = new User("testuser", "password123");
    when(userMapper.getByUsername(any())).thenReturn(null);
    
    // When
    String result = userService.createAccount(user);
    
    // Then
    assertNotNull(result);
    verify(userMapper).insertUser(user);
}
```

### 2. 后端集成测试

**位置**: `web+serve+sql/work-serve/src/test/java/`

**特点**:
- 测试完整的API端点
- 使用真实的数据库连接
- 测试控制器层
- 验证HTTP响应

**运行命令**:
```bash
mvn test -Dtest=*IntegrationTest -Dspring.profiles.active=test
```

### 3. API测试

**位置**: `web+serve+sql/api_test.js`

**特点**:
- 测试所有REST API端点
- 验证JSON响应格式
- 测试认证和授权
- 性能测试

**运行命令**:
```bash
cd web+serve+sql
node api_test.js
```

**测试覆盖的API**:
- 用户注册/登录
- 职位匹配
- 统计数据
- 图表数据
- 简历管理

### 4. 前端单元测试

**位置**: `web+serve+sql/work-web/src/test/`

**特点**:
- 使用Vitest测试框架
- 测试Vue.js组件
- 模拟外部依赖
- 快速反馈

**运行命令**:
```bash
cd web+serve+sql/work-web
npm run test
```

**示例测试**:
```javascript
import { mount } from '@vue/test-utils'
import UserNavBar from '@/components/UserNavBar.vue'

test('shows login button when user is not logged in', () => {
  const wrapper = mount(UserNavBar)
  expect(wrapper.text()).toContain('登录')
})
```

### 5. 前端E2E测试

**位置**: `web+serve+sql/work-web/src/test/e2e/`

**特点**:
- 使用Playwright
- 测试真实浏览器环境
- 模拟用户操作
- 跨浏览器测试

**运行命令**:
```bash
cd web+serve+sql/work-web
npm run test:e2e
```

## 🚀 运行测试

### 快速开始

使用自动化测试脚本：

```bash
# 给脚本执行权限
chmod +x web+serve+sql/run_tests.sh

# 运行所有测试
./web+serve+sql/run_tests.sh
```

### 分步运行

1. **启动测试环境**:
```bash
# 启动MySQL
sudo systemctl start mysql

# 启动Redis
sudo systemctl start redis

# 启动后端服务（测试模式）
cd web+serve+sql/work-serve
mvn spring-boot:run -Dspring.profiles.active=test
```

2. **运行后端测试**:
```bash
# 单元测试
mvn test -Dspring.profiles.active=test

# 集成测试
mvn test -Dtest=*IntegrationTest -Dspring.profiles.active=test

# 生成测试报告
mvn surefire-report:report
```

3. **运行前端测试**:
```bash
cd web+serve+sql/work-web

# 启动开发服务器
npm run dev

# 单元测试
npm run test

# 测试覆盖率
npm run test:coverage

# E2E测试
npm run test:e2e
```

4. **运行API测试**:
```bash
cd web+serve+sql
node api_test.js
```

### 持续集成

在CI/CD流水线中运行测试：

```yaml
# .github/workflows/test.yml
name: Tests
on: [push, pull_request]

jobs:
  test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      - name: Set up JDK 17
        uses: actions/setup-java@v3
        with:
          java-version: '17'
      - name: Set up Node.js
        uses: actions/setup-node@v3
        with:
          node-version: '16'
      - name: Run backend tests
        run: |
          cd web+serve+sql/work-serve
          mvn test -Dspring.profiles.active=test
      - name: Run frontend tests
        run: |
          cd web+serve+sql/work-web
          npm install
          npm run test
```

## 📊 测试报告

### 后端测试报告

- **Surefire报告**: `target/surefire-reports/`
- **JaCoCo覆盖率**: `target/site/jacoco/`
- **Maven测试报告**: `target/site/surefire-report.html`

### 前端测试报告

- **Vitest报告**: 控制台输出
- **覆盖率报告**: `coverage/` 目录
- **E2E报告**: `test-results/` 目录

### 查看报告

```bash
# 后端测试报告
cd web+serve+sql/work-serve
open target/site/surefire-report.html

# 前端覆盖率报告
cd web+serve+sql/work-web
open coverage/lcov-report/index.html

# E2E测试报告
cd web+serve+sql/work-web
npx playwright show-report
```

## 🔧 故障排除

### 常见问题

1. **数据库连接失败**:
```bash
# 检查MySQL服务状态
sudo systemctl status mysql

# 检查数据库配置
mysql -u root -p -e "SHOW DATABASES;"
```

2. **Redis连接失败**:
```bash
# 检查Redis服务状态
sudo systemctl status redis

# 测试Redis连接
redis-cli ping
```

3. **端口被占用**:
```bash
# 查找占用端口的进程
lsof -i :8080
lsof -i :5173

# 杀死进程
kill -9 <PID>
```

4. **依赖安装失败**:
```bash
# 清理Maven缓存
mvn clean

# 清理npm缓存
npm cache clean --force

# 重新安装依赖
mvn install
npm install
```

### 调试技巧

1. **启用详细日志**:
```properties
# application-test.properties
logging.level.org.paddleproject.paddle=DEBUG
logging.level.org.springframework.web=DEBUG
```

2. **使用调试模式**:
```bash
# 后端调试
mvn spring-boot:run -Dspring-boot.run.jvmArguments="-Xdebug -Xrunjdwp:transport=dt_socket,server=y,suspend=n,address=5005"

# 前端调试
npm run dev -- --debug
```

3. **查看测试日志**:
```bash
# 查看Maven测试日志
mvn test -Dspring.profiles.active=test -X

# 查看前端测试日志
npm run test -- --reporter=verbose
```

## 💡 最佳实践

### 测试编写原则

1. **AAA模式**: Arrange, Act, Assert
2. **单一职责**: 每个测试只测试一个功能
3. **独立性**: 测试之间不应相互依赖
4. **可读性**: 使用描述性的测试名称
5. **快速执行**: 测试应该快速完成

### 测试数据管理

1. **使用测试夹具**: 创建可重用的测试数据
2. **清理数据**: 每个测试后清理测试数据
3. **使用事务**: 在测试中使用事务回滚
4. **模拟外部服务**: 使用Mock避免外部依赖

### 性能测试

1. **API性能测试**:
```bash
# 使用Apache Bench
ab -n 1000 -c 10 http://localhost:8080/api/health

# 使用wrk
wrk -t12 -c400 -d30s http://localhost:8080/api/health
```

2. **前端性能测试**:
```bash
# 使用Lighthouse
npx lighthouse http://localhost:5173 --output html --output-path ./lighthouse-report.html
```

### 安全测试

1. **SQL注入测试**
2. **XSS攻击测试**
3. **CSRF攻击测试**
4. **认证绕过测试**

## 📞 支持

如果遇到测试问题，请：

1. 查看项目文档
2. 检查GitHub Issues
3. 联系开发团队
4. 提交Bug报告

---

**注意**: 本测试指南会随着项目发展持续更新，请定期查看最新版本。 