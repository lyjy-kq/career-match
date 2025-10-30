// 导入axios 和 element-plus的相关组件
import axios from 'axios';
import { useTokenStore } from "@/stores/token.js";
import { ElMessage, ElLoading } from "element-plus"; // 导入ElLoading
import router from "@/router/index.js";

const baseURL = "http://localhost:8080";
const instance = axios.create({ baseURL });

// 定义加载指示器
let loadingInstance = null;

// 请求拦截器
instance.interceptors.request.use(
    (config) => {
        const tokenStore = useTokenStore();
        if (tokenStore.token) {
            // 确保添加 Bearer 前缀
            config.headers.Authorization = `Bearer ${tokenStore.token}`;
            console.log('请求头设置token:', config.headers.Authorization);
        }

        // 显示加载指示器
        loadingInstance = ElLoading.service({
            fullscreen: true,
            text: '正在加载...',
            background: 'rgba(0, 0, 0, 0.7)' // 背景色可以根据需求调整
        });

        return config;
    },
    (err) => {
        // 如果请求错误，关闭加载指示器
        if (loadingInstance) loadingInstance.close();
        return Promise.reject(err);
    }
);

// 响应拦截器
instance.interceptors.response.use(
    (response) => {
        // 响应成功时，关闭加载指示器
        if (loadingInstance) loadingInstance.close();
        
        // 如果响应状态码不是200，也可能是业务逻辑错误
        if (response.data && response.data.code !== 200) {
            console.log(response.data)
            console.log('接口返回错误:', response.data);
        }
        
        return response;
    },
    (error) => {
        // 响应错误时，关闭加载指示器并处理错误
        if (loadingInstance) loadingInstance.close();

        // 记录详细错误信息
        console.error('请求错误:', error);
        
        // 处理特定错误
        if (error.response) {
            // 服务器返回了错误状态码
            console.error('错误状态码:', error.response.status);
            console.error('错误数据:', error.response.data);
            
            // 401错误可能是token过期
            if (error.response.status === 401) {
                ElMessage.error('登录已过期，请重新登录');
                const tokenStore = useTokenStore();
                tokenStore.removeToken();
                router.push('/');
                return Promise.reject(error);
            }
            
            // 显示服务器返回的错误信息
            if (error.response.data && error.response.data.message) {
                ElMessage.error(error.response.data.message);
            } else {
                ElMessage.error(`请求失败: ${error.response.status}`);
            }
        } else if (error.request) {
            // 请求发出但没有收到响应
            console.error('无响应错误:', error.request);
            ElMessage.error('服务器无响应，请检查网络连接');
        } else {
            // 请求配置出错
            console.error('请求配置错误:', error.message);
            ElMessage.error('请求配置错误');
        }
        
        return Promise.reject(error);
    }
);

export default instance;
