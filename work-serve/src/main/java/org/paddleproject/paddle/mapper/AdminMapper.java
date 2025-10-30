package org.paddleproject.paddle.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.paddleproject.paddle.entity.Admin;
import org.paddleproject.paddle.entity.User;
import org.paddleproject.paddle.entity.JobFullInformation;

import java.util.List;

@Mapper
public interface AdminMapper {
    
    // 管理员登录验证
    Admin login(@Param("username") String username, @Param("password") String password);
    
    // 根据用户名查找管理员
    Admin findByUsername(@Param("username") String username);
    
    // 根据ID查找管理员
    Admin findById(@Param("adminId") Integer adminId);
    
    // 创建管理员账号
    int createAdmin(Admin admin);
    
    // 更新管理员信息
    int updateAdmin(Admin admin);
    
    // 更新管理员头像
    int updateAvatar(@Param("adminId") Integer adminId, @Param("avatar") String avatar);
    
    // 更新管理员密码
    int updatePassword(@Param("adminId") Integer adminId, @Param("newPassword") String newPassword);
    
    // 更新最后登录时间
    int updateLastLoginTime(@Param("adminId") Integer adminId);
    
    // 删除管理员
    int deleteAdmin(@Param("adminId") Integer adminId);
    
    // 获取所有管理员列表
    List<Admin> getAllAdmins();
    
    // 获取所有用户列表（用于用户管理）
    List<User> getAllUsers();
    
    // 根据条件查询用户
    List<User> getUsersByCondition(@Param("username") String username, 
                                  @Param("email") String email, 
                                  @Param("status") Integer status);
    
    // 更新用户状态
    int updateUserStatus(@Param("userId") Integer userId, @Param("status") Integer status);
    
    // 删除用户
    int deleteUser(@Param("userId") Integer userId);
    
    // 根据用户名查找用户
    User findUserByUsername(@Param("username") String username);
    
    // 创建用户
    int createUser(User user);
    
    // 更新用户信息
    int updateUser(User user);
    
    // 获取统计数据
    int getTotalUsers();
    int getTotalJobs();
    int getTodayLogins();
    int getTotalMatches();
    
    // 获取指定表的行数
    int getTableCount(String tableName);
    
    // 获取所有职位（合并10张表）
    List<JobFullInformation> getAllJobs();
    
    List<JobFullInformation> getJobsPage(@Param("offset") int offset, @Param("pageSize") int pageSize);
    int getJobsCount();
    int insertJob(JobFullInformation job);
    int updateJob(JobFullInformation job);
    int deleteJob(@Param("id") int id);
    JobFullInformation getJobById(@Param("id") int id);
    
    List<JobFullInformation> searchJobs(@Param("company") String company, @Param("position") String position, @Param("skill") String skill, @Param("offset") int offset, @Param("pageSize") int pageSize);
    int searchJobsCount(@Param("company") String company, @Param("position") String position, @Param("skill") String skill);
    
    int getJobAllCount();
}
