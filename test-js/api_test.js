const axios = require('axios');

const BASE_URL = 'http://localhost:8080';
let authToken = null;

// 测试配置
const testConfig = {
    timeout: 10000,
    headers: {
        'Content-Type': 'application/json'
    }
};

// 测试用户数据
const testUser = {
    username: 'testuser_' + Date.now(),
    password: 'password123',
    accountName: 'Test User',
    email: 'test@example.com'
};

// 测试多城市数据
const testMultiCityData = {
    content: '测试简历内容：Java开发工程师，3年经验，熟悉Spring Boot、MySQL等技术栈',
    locations: ['北京', '上海', '深圳'],  // 多城市选择
    minSalary: 10000,
    maxSalary: 20000
};

// 颜色输出函数
const colors = {
    green: (text) => `\x1b[32m${text}\x1b[0m`,
    red: (text) => `\x1b[31m${text}\x1b[0m`,
    yellow: (text) => `\x1b[33m${text}\x1b[0m`,
    blue: (text) => `\x1b[34m${text}\x1b[0m`
};

// 测试结果统计
let testResults = {
    total: 0,
    passed: 0,
    failed: 0,
    errors: []
};

// 测试辅助函数
function logTest(name, success, message = '') {
    testResults.total++;
    if (success) {
        testResults.passed++;
        console.log(colors.green(`✅ ${name}: 通过`));
    } else {
        testResults.failed++;
        testResults.errors.push({ name, message });
        console.log(colors.red(`❌ ${name}: 失败 - ${message}`));
    }
}

function logInfo(message) {
    console.log(colors.blue(`ℹ️  ${message}`));
}

function logWarning(message) {
    console.log(colors.yellow(`⚠️  ${message}`));
}

// API测试函数
async function testUserRegistration() {
    logInfo('开始测试用户注册功能...');
    
    try {
        const response = await axios.post(`${BASE_URL}/user/register`, testUser, testConfig);
        
        if (response.status === 200 && response.data.code === 200) {
            logTest('用户注册', true);
            return true;
        } else {
            logTest('用户注册', false, `状态码: ${response.status}, 响应: ${JSON.stringify(response.data)}`);
            return false;
        }
    } catch (error) {
        logTest('用户注册', false, error.message);
        return false;
    }
}

async function testUserLogin() {
    logInfo('开始测试用户登录功能...');
    
    try {
        const response = await axios.post(`${BASE_URL}/user/login`, {
            username: testUser.username,
            password: testUser.password
        }, testConfig);
        
        if (response.status === 200 && response.data.code === 200) {
            authToken = response.data.data.token;
            logTest('用户登录', true);
            return true;
        } else {
            logTest('用户登录', false, `状态码: ${response.status}, 响应: ${JSON.stringify(response.data)}`);
            return false;
        }
    } catch (error) {
        logTest('用户登录', false, error.message);
        return false;
    }
}

async function testJobMatching() {
    logInfo('开始测试职位匹配功能...');
    
    if (!authToken) {
        logWarning('跳过职位匹配测试 - 未登录');
        return false;
    }
    
    try {
        // 测试单城市匹配
        const singleCityData = {
            skills: ['Java', 'Spring Boot', 'MySQL'],
            experience: '3-5年',
            location: '武汉',
            salary: '10k-20k'
        };
        
        const singleResponse = await axios.post(`${BASE_URL}/match/job`, singleCityData, {
            ...testConfig,
            headers: {
                ...testConfig.headers,
                'Authorization': `Bearer ${authToken}`
            }
        });
        
        if (singleResponse.status === 200) {
            logTest('职位匹配 - 单城市', true);
        } else {
            logTest('职位匹配 - 单城市', false, `状态码: ${singleResponse.status}`);
        }
        
        // 测试多城市匹配
        const multiCityData = {
            skills: ['Java', 'Spring Boot', 'MySQL'],
            experience: '3-5年',
            locations: ['北京', '上海', '深圳'],  // 多城市
            salary: '10k-20k'
        };
        
        const multiResponse = await axios.post(`${BASE_URL}/match/job`, multiCityData, {
            ...testConfig,
            headers: {
                ...testConfig.headers,
                'Authorization': `Bearer ${authToken}`
            }
        });
        
        if (multiResponse.status === 200) {
            logTest('职位匹配 - 多城市', true);
            return true;
        } else {
            logTest('职位匹配 - 多城市', false, `状态码: ${multiResponse.status}`);
            return false;
        }
    } catch (error) {
        logTest('职位匹配', false, error.message);
        return false;
    }
}

async function testStatisticsAPI() {
    logInfo('开始测试统计数据API...');
    
    try {
        const response = await axios.get(`${BASE_URL}/statistics/home`, testConfig);
        
        if (response.status === 200) {
            logTest('统计数据API', true);
            return true;
        } else {
            logTest('统计数据API', false, `状态码: ${response.status}`);
            return false;
        }
    } catch (error) {
        logTest('统计数据API', false, error.message);
        return false;
    }
}

async function testChartAPI() {
    logInfo('开始测试图表数据API...');
    
    try {
        const response = await axios.get(`${BASE_URL}/charts/salary`, testConfig);
        
        if (response.status === 200) {
            logTest('图表数据API', true);
            return true;
        } else {
            logTest('图表数据API', false, `状态码: ${response.status}`);
            return false;
        }
    } catch (error) {
        logTest('图表数据API', false, error.message);
        return false;
    }
}

async function testDrawAPI() {
    logInfo('开始测试绘图API...');
    
    try {
        // 测试获取能力要求数据
        const skillResponse = await axios.get(`${BASE_URL}/draw/pie1`, testConfig);
        if (skillResponse.status === 200) {
            logTest('绘图API - 能力要求', true);
        } else {
            logTest('绘图API - 能力要求', false, `状态码: ${skillResponse.status}`);
        }
        
        // 测试获取职责要求数据
        const divideResponse = await axios.get(`${BASE_URL}/draw/pie2`, testConfig);
        if (divideResponse.status === 200) {
            logTest('绘图API - 职责要求', true);
        } else {
            logTest('绘图API - 职责要求', false, `状态码: ${divideResponse.status}`);
        }
        
        return true;
    } catch (error) {
        logTest('绘图API', false, error.message);
        return false;
    }
}

async function testResumeAPI() {
    logInfo('开始测试简历API...');
    
    if (!authToken) {
        logWarning('跳过简历API测试 - 未登录');
        return false;
    }
    
    try {
        const response = await axios.get(`${BASE_URL}/resume/list`, {
            ...testConfig,
            headers: {
                ...testConfig.headers,
                'Authorization': `Bearer ${authToken}`
            }
        });
        
        if (response.status === 200) {
            logTest('简历API', true);
            return true;
        } else {
            logTest('简历API', false, `状态码: ${response.status}`);
            return false;
        }
    } catch (error) {
        logTest('简历API', false, error.message);
        return false;
    }
}

async function testHealthCheck() {
    logInfo('开始测试健康检查...');
    
    try {
        const response = await axios.get(`${BASE_URL}/actuator/health`, testConfig);
        
        if (response.status === 200) {
            logTest('健康检查', true);
            return true;
        } else {
            logTest('健康检查', false, `状态码: ${response.status}`);
            return false;
        }
    } catch (error) {
        logTest('健康检查', false, error.message);
        return false;
    }
}

// 主测试函数
async function runAllTests() {
    console.log(colors.blue('🚀 开始WHU-Career_match API测试...\n'));
    
    // 检查服务是否运行
    logInfo('检查后端服务状态...');
    try {
        await axios.get(`${BASE_URL}/actuator/health`, { timeout: 5000 });
        logTest('后端服务状态', true);
    } catch (error) {
        logTest('后端服务状态', false, '后端服务未运行，请先启动服务');
        console.log(colors.red('\n❌ 测试终止：后端服务未运行'));
        console.log(colors.yellow('请运行以下命令启动后端服务：'));
        console.log(colors.yellow('cd web+serve+sql/work-serve'));
        console.log(colors.yellow('mvn spring-boot:run'));
        return;
    }
    
    // 运行所有测试
    await testHealthCheck();
    await testUserRegistration();
    await testUserLogin();
    await testJobMatching();
    await testStatisticsAPI();
    await testChartAPI();
    await testDrawAPI();
    await testResumeAPI();
    
    // 输出测试结果
    console.log('\n' + '='.repeat(50));
    console.log(colors.blue('📊 测试结果汇总'));
    console.log('='.repeat(50));
    console.log(`总测试数: ${testResults.total}`);
    console.log(colors.green(`通过: ${testResults.passed}`));
    console.log(colors.red(`失败: ${testResults.failed}`));
    console.log(`成功率: ${((testResults.passed / testResults.total) * 100).toFixed(1)}%`);
    
    if (testResults.errors.length > 0) {
        console.log('\n' + colors.red('❌ 失败详情:'));
        testResults.errors.forEach(error => {
            console.log(colors.red(`  - ${error.name}: ${error.message}`));
        });
    }
    
    if (testResults.failed === 0) {
        console.log('\n' + colors.green('🎉 所有测试通过！'));
    } else {
        console.log('\n' + colors.yellow('⚠️  部分测试失败，请检查相关功能'));
    }
}

// 运行测试
if (require.main === module) {
    runAllTests().catch(error => {
        console.error(colors.red('测试执行出错:'), error);
        process.exit(1);
    });
}

module.exports = {
    runAllTests,
    testUserRegistration,
    testUserLogin,
    testJobMatching,
    testStatisticsAPI,
    testChartAPI,
    testDrawAPI,
    testResumeAPI,
    testHealthCheck
}; 