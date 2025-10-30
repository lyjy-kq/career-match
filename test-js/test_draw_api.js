const axios = require('axios');

const BASE_URL = 'http://localhost:8080'; // 根据实际后端端口调整

async function testDrawAPI() {
    console.log('开始测试Draw API...\n');

    try {
        // 测试获取能力要求数据
        console.log('1. 测试 /draw/pie1 (能力要求数据)');
        const skillResponse = await axios.get(`${BASE_URL}/draw/pie1`);
        console.log('状态码:', skillResponse.status);
        console.log('数据:', JSON.stringify(skillResponse.data, null, 2));
        console.log('');

        // 测试获取职责要求数据
        console.log('2. 测试 /draw/pie2 (职责要求数据)');
        const divideResponse = await axios.get(`${BASE_URL}/draw/pie2`);
        console.log('状态码:', divideResponse.status);
        console.log('数据:', JSON.stringify(divideResponse.data, null, 2));
        console.log('');

        // 测试获取所有数据
        console.log('3. 测试 /draw (所有数据)');
        const allResponse = await axios.get(`${BASE_URL}/draw`);
        console.log('状态码:', allResponse.status);
        console.log('数据:', JSON.stringify(allResponse.data, null, 2));
        console.log('');

        // 测试获取标签映射配置
        console.log('4. 测试 /draw/mapping (获取标签映射)');
        const mappingResponse = await axios.get(`${BASE_URL}/draw/mapping`);
        console.log('状态码:', mappingResponse.status);
        console.log('映射配置:', JSON.stringify(mappingResponse.data, null, 2));
        console.log('');

        // 测试添加标签映射
        console.log('5. 测试 /draw/mapping (添加标签映射)');
        const addMappingResponse = await axios.post(`${BASE_URL}/draw/mapping`, null, {
            params: {
                type: 'skill',
                tag: 'testtag',
                chineseName: '测试标签'
            }
        });
        console.log('状态码:', addMappingResponse.status);
        console.log('添加结果:', JSON.stringify(addMappingResponse.data, null, 2));
        console.log('');

        // 验证添加的映射
        console.log('6. 验证新添加的映射');
        const verifyMappingResponse = await axios.get(`${BASE_URL}/draw/mapping`);
        console.log('状态码:', verifyMappingResponse.status);
        console.log('更新后的映射配置:', JSON.stringify(verifyMappingResponse.data, null, 2));
        console.log('');

        console.log('✅ 所有API测试通过！');

    } catch (error) {
        console.error('❌ API测试失败:', error.message);
        if (error.response) {
            console.error('响应状态:', error.response.status);
            console.error('响应数据:', error.response.data);
        }
    }
}

// 运行测试
testDrawAPI(); 