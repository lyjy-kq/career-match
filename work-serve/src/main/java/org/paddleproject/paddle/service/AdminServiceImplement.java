package org.paddleproject.paddle.service;

import lombok.extern.slf4j.Slf4j;
import org.paddleproject.paddle.entity.Admin;
import org.paddleproject.paddle.entity.JobFullInformation;
import org.paddleproject.paddle.entity.Result;
import org.paddleproject.paddle.entity.User;
import org.paddleproject.paddle.mapper.AdminMapper;
import org.paddleproject.paddle.utils.TokenUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class AdminServiceImplement implements AdminService {
    
    @Autowired
    private AdminMapper adminMapper;
    
    @Override
    public String login(Admin admin) {
        try {
            log.info("管理员登录请求 - 用户名: {}", admin.getUsername());
            
            // 验证管理员账号密码
            Admin foundAdmin = adminMapper.login(admin.getUsername(), admin.getPassword());
            
            if (foundAdmin != null) {
                // 更新最后登录时间
                adminMapper.updateLastLoginTime(foundAdmin.getAdminId());
                
                // 生成token，包含管理员信息
                String token = TokenUtil.generateToken(foundAdmin);
                
                log.info("管理员登录成功 - 管理员ID: {}, 用户名: {}", foundAdmin.getAdminId(), foundAdmin.getUsername());
                return token;
            } else {
                log.warn("管理员登录失败 - 用户名: {}, 原因: 账号或密码错误", admin.getUsername());
                return null;
            }
        } catch (Exception e) {
            log.error("管理员登录异常", e);
            return null;
        }
    }
    
    @Override
    public Admin getAdminInfo(Integer adminId) {
        try {
            return adminMapper.findById(adminId);
        } catch (Exception e) {
            log.error("获取管理员信息异常", e);
            return null;
        }
    }
    
    @Override
    public boolean createAdmin(Admin admin) {
        try {
            // 检查用户名是否已存在
            Admin existingAdmin = adminMapper.findByUsername(admin.getUsername());
            if (existingAdmin != null) {
                log.warn("创建管理员失败 - 用户名已存在: {}", admin.getUsername());
                return false;
            }
            
            int result = adminMapper.createAdmin(admin);
            if (result > 0) {
                log.info("创建管理员成功 - 用户名: {}", admin.getUsername());
                return true;
            } else {
                log.error("创建管理员失败 - 用户名: {}", admin.getUsername());
                return false;
            }
        } catch (Exception e) {
            log.error("创建管理员异常", e);
            return false;
        }
    }
    
    @Override
    public boolean updateAdmin(Admin admin) {
        try {
            int result = adminMapper.updateAdmin(admin);
            if (result > 0) {
                log.info("更新管理员信息成功 - 管理员ID: {}", admin.getAdminId());
                return true;
            } else {
                log.error("更新管理员信息失败 - 管理员ID: {}", admin.getAdminId());
                return false;
            }
        } catch (Exception e) {
            log.error("更新管理员信息异常", e);
            return false;
        }
    }
    
    @Override
    public boolean updatePassword(Integer adminId, String oldPassword, String newPassword) {
        try {
            // 先验证旧密码
            Admin admin = adminMapper.findById(adminId);
            if (admin == null || !admin.getPassword().equals(oldPassword)) {
                log.warn("更新管理员密码失败 - 管理员ID: {}, 原因: 旧密码错误", adminId);
                return false;
            }
            
            int result = adminMapper.updatePassword(adminId, newPassword);
            if (result > 0) {
                log.info("更新管理员密码成功 - 管理员ID: {}", adminId);
                return true;
            } else {
                log.error("更新管理员密码失败 - 管理员ID: {}", adminId);
                return false;
            }
        } catch (Exception e) {
            log.error("更新管理员密码异常", e);
            return false;
        }
    }
    
    @Override
    public boolean deleteAdmin(Integer adminId) {
        try {
            int result = adminMapper.deleteAdmin(adminId);
            if (result > 0) {
                log.info("删除管理员成功 - 管理员ID: {}", adminId);
                return true;
            } else {
                log.error("删除管理员失败 - 管理员ID: {}", adminId);
                return false;
            }
        } catch (Exception e) {
            log.error("删除管理员异常", e);
            return false;
        }
    }
    
    @Override
    public List<Admin> getAllAdmins() {
        try {
            return adminMapper.getAllAdmins();
        } catch (Exception e) {
            log.error("获取所有管理员列表异常", e);
            return null;
        }
    }
    
    @Override
    public List<User> getAllUsers() {
        try {
            return adminMapper.getAllUsers();
        } catch (Exception e) {
            log.error("获取所有用户列表异常", e);
            return null;
        }
    }
    
    @Override
    public List<User> getUsersByCondition(String username, String email, Integer status) {
        try {
            return adminMapper.getUsersByCondition(username, email, status);
        } catch (Exception e) {
            log.error("根据条件查询用户异常", e);
            return null;
        }
    }
    
    @Override
    public boolean updateUserStatus(Integer userId, Integer status) {
        try {
            int result = adminMapper.updateUserStatus(userId, status);
            if (result > 0) {
                log.info("更新用户状态成功 - 用户ID: {}, 状态: {}", userId, status);
                return true;
            } else {
                log.error("更新用户状态失败 - 用户ID: {}", userId);
                return false;
            }
        } catch (Exception e) {
            log.error("更新用户状态异常", e);
            return false;
        }
    }
    
    @Override
    public boolean deleteUser(Integer userId) {
        try {
            int result = adminMapper.deleteUser(userId);
            if (result > 0) {
                log.info("删除用户成功 - 用户ID: {}", userId);
                return true;
            } else {
                log.error("删除用户失败 - 用户ID: {}", userId);
                return false;
            }
        } catch (Exception e) {
            log.error("删除用户异常", e);
            return false;
        }
    }
    
    @Override
    public boolean createUser(User user) {
        try {
            // 检查用户名是否已存在
            User existingUser = adminMapper.findUserByUsername(user.getUsername());
            if (existingUser != null) {
                log.warn("创建用户失败 - 用户名已存在: {}", user.getUsername());
                return false;
            }
            
            // 设置默认状态为正常
            if (user.getStatus() == null) {
                user.setStatus(1);
            }
            
            int result = adminMapper.createUser(user);
            if (result > 0) {
                log.info("创建用户成功 - 用户名: {}", user.getUsername());
                return true;
            } else {
                log.error("创建用户失败 - 用户名: {}", user.getUsername());
                return false;
            }
        } catch (Exception e) {
            log.error("创建用户异常", e);
            return false;
        }
    }
    
    @Override
    public boolean updateUser(User user) {
        try {
            int result = adminMapper.updateUser(user);
            if (result > 0) {
                log.info("更新用户信息成功 - 用户ID: {}", user.getUserId());
                return true;
            } else {
                log.error("更新用户信息失败 - 用户ID: {}", user.getUserId());
                return false;
            }
        } catch (Exception e) {
            log.error("更新用户信息异常", e);
            return false;
        }
    }
    
    @Override
    public Map<String, Object> getStatistics() {
        try {
            Map<String, Object> stats = new HashMap<>();
            stats.put("totalUsers", adminMapper.getTotalUsers());
            int totalJobs = adminMapper.getJobAllCount();
            stats.put("totalJobs", totalJobs);
            stats.put("todayLogins", adminMapper.getTodayLogins());
            return stats;
        } catch (Exception e) {
            log.error("获取统计数据异常", e);
            return null;
        }
    }
    
    @Override
    public boolean updateAvatar(Integer adminId, String avatar) {
        try {
            int result = adminMapper.updateAvatar(adminId, avatar);
            if (result > 0) {
                log.info("更新管理员头像成功 - 管理员ID: {}", adminId);
                return true;
            } else {
                log.error("更新管理员头像失败 - 管理员ID: {}", adminId);
                return false;
            }
        } catch (Exception e) {
            log.error("更新管理员头像异常", e);
            return false;
        }
    }
    
    @Override
    public Admin getFirstAdmin() {
        List<Admin> admins = getAllAdmins();
        if (admins != null && !admins.isEmpty()) {
            return admins.get(0);
        }
        return null;
    }
    
    @Override
    public Result getAllJobs() {
        try {
            List<JobFullInformation> jobs = adminMapper.getAllJobs();
            return Result.success(jobs);
        } catch (Exception e) {
            log.error("获取所有职位异常", e);
            return Result.error("获取职位列表失败");
        }
    }
    
    @Override
    public Result getJobsPage(int pageNum, int pageSize) {
        int offset = (pageNum - 1) * pageSize;
        List<JobFullInformation> jobs = adminMapper.getJobsPage(offset, pageSize);
        int total = adminMapper.getJobsCount();
        Map<String, Object> data = new HashMap<>();
        data.put("list", jobs);
        data.put("total", total);
        return Result.success(data);
    }

    @Override
    public Result createJob(JobFullInformation job) {
        int res = adminMapper.insertJob(job);
        return res > 0 ? Result.success("新增成功") : Result.error("新增失败");
    }

    @Override
    public Result updateJob(JobFullInformation job) {
        int res = adminMapper.updateJob(job);
        return res > 0 ? Result.success("修改成功") : Result.error("修改失败");
    }

    @Override
    public Result deleteJob(int id) {
        int res = adminMapper.deleteJob(id);
        return res > 0 ? Result.success("删除成功") : Result.error("删除失败");
    }

    @Override
    public Result getJobById(int id) {
        JobFullInformation job = adminMapper.getJobById(id);
        return job != null ? Result.success(job) : Result.error("未找到");
    }

    @Override
    public Result searchJobs(String company, String position, String skill, int pageNum, int pageSize) {
        int offset = (pageNum - 1) * pageSize;
        List<JobFullInformation> jobs = adminMapper.searchJobs(company, position, skill, offset, pageSize);
        int total = adminMapper.searchJobsCount(company, position, skill);
        Map<String, Object> data = new HashMap<>();
        data.put("list", jobs);
        data.put("total", total);
        return Result.success(data);
    }
}
