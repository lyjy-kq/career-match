package org.paddleproject.paddle.service;

import org.paddleproject.paddle.entity.Admin;
import org.paddleproject.paddle.entity.User;
import org.paddleproject.paddle.entity.Result;

import java.util.List;
import java.util.Map;

public interface AdminService {
    
    // 管理员登录
    String login(Admin admin);
    
    // 根据ID获取管理员信息
    Admin getAdminInfo(Integer adminId);
    
    // 创建管理员账号
    boolean createAdmin(Admin admin);
    
    // 更新管理员信息
    boolean updateAdmin(Admin admin);
    
    // 更新管理员头像
    boolean updateAvatar(Integer adminId, String avatar);
    
    // 更新管理员密码
    boolean updatePassword(Integer adminId, String oldPassword, String newPassword);
    
    // 删除管理员
    boolean deleteAdmin(Integer adminId);
    
    // 获取所有管理员列表
    List<Admin> getAllAdmins();
    
    // 获取第一个管理员
    Admin getFirstAdmin();
    
    // 获取所有用户列表
    List<User> getAllUsers();
    
    // 根据条件查询用户
    List<User> getUsersByCondition(String username, String email, Integer status);
    
    // 更新用户状态
    boolean updateUserStatus(Integer userId, Integer status);
    
    // 删除用户
    boolean deleteUser(Integer userId);
    
    // 创建用户
    boolean createUser(User user);
    
    // 更新用户信息
    boolean updateUser(User user);
    
    // 获取统计数据
    Map<String, Object> getStatistics();
    
    // 获取所有职位
    Result getAllJobs();
    
    // 职位分页和增删改查（仅job_all表）
    Result getJobsPage(int pageNum, int pageSize);
    Result createJob(org.paddleproject.paddle.entity.JobFullInformation job);
    Result updateJob(org.paddleproject.paddle.entity.JobFullInformation job);
    Result deleteJob(int id);
    Result getJobById(int id);
    
    // 职位条件查询
    Result searchJobs(String company, String position, String skill, int pageNum, int pageSize);
}
