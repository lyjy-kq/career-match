import { defineStore } from "pinia";
import { ref } from "vue";
import { getUserInfoService, userLogoutService } from "@/api/login.js";
import { useTokenStore } from "./token.js";
import router from "@/router/index.js";

export const useUserStore = defineStore("user", () => {
    const userInfo = ref({});
    const isLoggedIn = ref(false);
    const useToken = useTokenStore();

    // 设置用户信息
    const setUserInfo = (info) => {
        userInfo.value = info;
        isLoggedIn.value = true;
    };

    // 清除用户信息
    const clearUserInfo = () => {
        userInfo.value = {};
        isLoggedIn.value = false;
    };

    // 获取用户信息
    const fetchUserInfo = async () => {
        try {
            const response = await getUserInfoService();
            if (response.data.code === 200) {
                setUserInfo(response.data.data);
                return response.data.data;
            }
        } catch (error) {
            console.error('获取用户信息失败:', error);
            // 如果获取用户信息失败，可能是token过期，清除登录状态
            logout();
        }
        return null;
    };

    // 退出登录
    const logout = async () => {
        try {
            await userLogoutService();
        } catch (error) {
            console.error('退出登录失败:', error);
        } finally {
            // 无论成功失败都要清除本地状态
            clearUserInfo();
            useToken.removeToken();
            router.push('/');
        }
    };

    // 检查登录状态
    const checkLoginStatus = () => {
        const token = useToken.token;
        if (token && !isLoggedIn.value) {
            // 有token但没有用户信息，尝试获取用户信息
            fetchUserInfo();
        }
        return isLoggedIn.value;
    };

    return {
        userInfo,
        isLoggedIn,
        setUserInfo,
        clearUserInfo,
        fetchUserInfo,
        logout,
        checkLoginStatus
    };
}, {
    persist: true
}); 