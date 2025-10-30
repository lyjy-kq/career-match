import request from "@/tool/request.js";

// 管理员登录
export const adminLoginService = (loginData) => {
    const params = new URLSearchParams()
    for (let key in loginData) {
        params.append(key, loginData[key]);
    }
    return request.post('/admin/login', params);
}

// 获取管理员信息
export const getAdminInfoService = () => {
    return request.get('/admin/info');
}

// 更新管理员信息
export const updateAdminInfoService = (adminData) => {
    return request.post('/admin/update', adminData);
}

// 更新管理员头像
export const updateAdminAvatarService = (avatar) => {
    return request.post('/admin/updateAvatar', { avatar });
}

// 修改管理员密码
export const changeAdminPasswordService = (passwordData) => {
    const params = new URLSearchParams()
    for (let key in passwordData) {
        params.append(key, passwordData[key]);
    }
    return request.post('/admin/changePassword', params);
}

// 获取统计数据
export const getStatisticsService = () => {
    return request.get('/admin/statistics');
}

// 获取所有用户列表
export const getAllUsersService = () => {
    return request.get('/admin/users');
}

// 搜索用户
export const searchUsersService = (params) => {
    return request.get('/admin/users/search', { params });
}

// 更新用户状态
export const updateUserStatusService = (userId, status) => {
    const params = new URLSearchParams()
    params.append('status', status);
    return request.post(`/admin/users/${userId}/status`, params);
}

// 删除用户
export const deleteUserService = (userId) => {
    return request.delete(`/admin/users/${userId}`);
}

// 创建用户
export const createUserService = (userData) => {
    return request.post('/admin/users', userData);
}

// 更新用户
export const updateUserService = (userId, userData) => {
    return request.put(`/admin/users/${userId}`, userData);
}

// 获取所有管理员列表
export const getAllAdminsService = () => {
    return request.get('/admin/admins');
}

// 创建管理员
export const createAdminService = (adminData) => {
    return request.post('/admin/admins', adminData);
}

// 删除管理员
export const deleteAdminService = (adminId) => {
    return request.delete(`/admin/admins/${adminId}`);
}

// 获取所有职位
export const getAllJobsService = () => {
    return request.get('/admin/jobs');
}

// 职位分页
export const getJobsPageService = (params) => request.get('/admin/jobs/page', { params });

// 新增职位
export const createJobService = (data) => request.post('/admin/jobs', data);

// 修改职位
export const updateJobService = (data) => request.put('/admin/jobs', data);

// 删除职位
export const deleteJobService = (id) => request.delete('/admin/jobs', { params: { id } });

// 获取单个职位
export const getJobDetailService = (id) => request.get(`/admin/jobs/${id}`);

// 职位条件查询
export const searchJobsService = (params) => request.get('/admin/jobs/search', { params }); 

// 更新岗位数据
export const updateJobsService = () => {
    return request.post('/api/update-jobs');
} 

// 批量插入职位数据
export const bulkInsertJobsService = (jobsList) => {
    return request.post('/job/bulk-insert', jobsList);
}




















