import request from "@/tool/request.js";

export const userRegisterService = (registerData) => {
    // 借助urlSearchParams传递
    const params = new URLSearchParams()
    for (let key in registerData) {
        params.append(key, registerData[key]);
    }
    return request.post('/user/register', params);
}

export const userLoginService = (loginData) => {
    const params = new URLSearchParams()
    for (let key in loginData) {
        params.append(key, loginData[key]);
    }
    return request.post('/user/login', params);
}

export const adminLoginService = (loginData) => {
    const params = new URLSearchParams()
    for (let key in loginData) {
        params.append(key, loginData[key]);
    }
    return request.post('/admin/login', params);
}

export const userLogoutService = () => {
    return request.post('/user/logout');
}

export const getUserInfoService = () => {
    return request.get('/user/info');
}

export const updateUserInfoService = (userData) => {
    return request.post('/user/update', userData);
}

export const changePasswordService = (passwordData) => {
    const params = new URLSearchParams()
    for (let key in passwordData) {
        params.append(key, passwordData[key]);
    }
    return request.post('/user/changePassword', params);
}

export const updateAvatarService = (avatar) => {
    // 使用请求体传输大型数据，而不是URL参数
    return request.post('/user/updateAvatar', {
        avatar: avatar
    });
}

export const resetPasswordService = (email) => {
    const params = new URLSearchParams()
    params.append('email', email);
    return request.post('/user/resetPassword', params);
}

export const deleteAccountService = () => {
    return request.post('/user/delete');
}

export const checkUsernameService = (username) => {
    return request.get('/user/checkUsername', {
        params: { username }
    });
}

export const checkEmailService = (email) => {
    return request.get('/user/checkEmail', {
        params: { email }
    });
}