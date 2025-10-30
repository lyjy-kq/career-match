package org.paddleproject.paddle.controller;

import lombok.extern.slf4j.Slf4j;
import org.paddleproject.paddle.entity.Admin;
import org.paddleproject.paddle.entity.Result;
import org.paddleproject.paddle.entity.User;
import org.paddleproject.paddle.service.AdminService;
import org.paddleproject.paddle.utils.TokenUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@CrossOrigin(origins="*")
@RestController
public class AdminController {
    
    @Autowired
    private AdminService adminService;
    
    @PostMapping("/admin/login")
    public Result adminLogin(@RequestParam(required = false) String username,
                             @RequestParam(required = false) String password,
                             @RequestParam(required = false) String inviteCode) {
        log.info("管理员登录请求 - 用户名: {}，邀请码: {}", username, inviteCode);
        final String INVITE_CODE = "INVITE-ADMIN-2024";
        try {
            // 邀请码登录
            if (inviteCode != null && inviteCode.equals(INVITE_CODE)) {
                Admin admin = adminService.getFirstAdmin();
                if (admin != null) {
                    String token = TokenUtil.generateToken(admin);
                    admin.setPassword(null);
                    if (admin.getRole() == null) {
                        admin.setRole("admin");
                    }
                    Map<String, Object> data = new HashMap<>();
                    data.put("token", token);
                    data.put("user", admin);
                    return Result.success(data);
                } else {
                    return Result.error("未找到管理员账户");
                }
            }
            // 原有账号密码登录逻辑
            if (username != null && password != null) {
                Admin admin = new Admin(username, password);
                String token = adminService.login(admin);
                if (token != null) {
                    Admin adminFromToken = TokenUtil.parsePayloadWithAdmin(token);
                    if (adminFromToken != null && adminFromToken.getAdminId() != null) {
                        Admin fullAdmin = adminService.getAdminInfo(adminFromToken.getAdminId());
                        if (fullAdmin != null) {
                            fullAdmin.setPassword(null);
                            if (fullAdmin.getRole() == null) {
                                fullAdmin.setRole("admin");
                            }
                            Map<String, Object> data = new HashMap<>();
                            data.put("token", token);
                            data.put("user", fullAdmin);
                            return Result.success(data);
                        } else {
                            return Result.error("获取管理员信息失败");
                        }
                    } else {
                        return Result.error("登录验证失败");
                    }
                } else {
                    return Result.error("管理员账号或密码错误");
                }
            }
            return Result.error("请提供账号密码或邀请码");
        } catch (Exception e) {
            log.error("管理员登录异常", e);
            return Result.error("登录失败，请稍后重试");
        }
    }
    
    @GetMapping("/admin/info")
    public Result getAdminInfo(HttpServletRequest request) {
        try {
            String token = request.getHeader("Authorization");
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
                Admin adminFromToken = TokenUtil.parsePayloadWithAdmin(token);
                Admin admin = adminService.getAdminInfo(adminFromToken.getAdminId());
                if (admin != null) {
                    // 不返回密码信息
                    admin.setPassword(null);
                    // 确保role字段存在
                    if (admin.getRole() == null) {
                        admin.setRole("admin");
                    }
                    return Result.success(admin);
                }
            }
            return Result.error("获取管理员信息失败");
        } catch (Exception e) {
            log.error("获取管理员信息异常", e);
            return Result.error("获取管理员信息失败");
        }
    }
    
    @PostMapping("/admin/update")
    public Result updateAdminInfo(@RequestBody Admin admin, HttpServletRequest request) {
        try {
            String token = request.getHeader("Authorization");
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
                Admin adminFromToken = TokenUtil.parsePayloadWithAdmin(token);
                admin.setAdminId(adminFromToken.getAdminId());
                
                boolean success = adminService.updateAdmin(admin);
                if (success) {
                    return Result.success("更新成功");
                } else {
                    return Result.error("更新失败");
                }
            }
            return Result.error("更新失败");
        } catch (Exception e) {
            log.error("更新管理员信息异常", e);
            return Result.error("更新失败");
        }
    }
    
    @PostMapping("/admin/updateAvatar")
    public Result updateAvatar(@RequestBody Map<String, String> requestBody, HttpServletRequest request) {
        try {
            String avatar = requestBody.get("avatar");
            log.info("收到管理员头像更新请求，头像数据长度: {}", avatar != null ? avatar.length() : 0);
            
            String token = request.getHeader("Authorization");
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
                Admin adminFromToken = TokenUtil.parsePayloadWithAdmin(token);
                
                // 检查头像数据是否过长 - 增加限制到10MB
                if (avatar != null && avatar.length() > 10 * 1024 * 1024) {
                    log.warn("头像数据过大: {} 字节", avatar.length());
                    return Result.error("头像数据过大，请上传小于10MB的图片");
                }
                
                boolean success = adminService.updateAvatar(adminFromToken.getAdminId(), avatar);
                if (success) {
                    log.info("管理员 {} 头像更新成功", adminFromToken.getAdminId());
                    return Result.success("头像更新成功");
                } else {
                    log.error("管理员 {} 头像更新失败", adminFromToken.getAdminId());
                    return Result.error("头像更新失败");
                }
            }
            log.error("头像更新失败：无效的token");
            return Result.error("头像更新失败");
        } catch (Exception e) {
            log.error("头像更新异常", e);
            return Result.error("头像更新失败：" + e.getMessage());
        }
    }
    
    @PostMapping("/admin/changePassword")
    public Result changeAdminPassword(@RequestParam String oldPassword, 
                                     @RequestParam String newPassword,
                                     HttpServletRequest request) {
        try {
            String token = request.getHeader("Authorization");
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
                Admin adminFromToken = TokenUtil.parsePayloadWithAdmin(token);
                
                boolean success = adminService.updatePassword(adminFromToken.getAdminId(), oldPassword, newPassword);
                if (success) {
                    return Result.success("密码修改成功");
                } else {
                    return Result.error("密码修改失败，请确认原密码是否正确");
                }
            }
            return Result.error("密码修改失败");
        } catch (Exception e) {
            log.error("修改管理员密码异常", e);
            return Result.error("密码修改失败");
        }
    }
    
    @GetMapping("/admin/statistics")
    public Result getStatistics(HttpServletRequest request) {
        try {
            String token = request.getHeader("Authorization");
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
                Admin adminFromToken = TokenUtil.parsePayloadWithAdmin(token);
                if (adminFromToken != null) {
                    Map<String, Object> stats = adminService.getStatistics();
                    if (stats != null) {
                        return Result.success(stats);
                    } else {
                        return Result.error("获取统计数据失败");
                    }
                }
            }
            return Result.error("获取统计数据失败");
        } catch (Exception e) {
            log.error("获取统计数据异常", e);
            return Result.error("获取统计数据失败");
        }
    }
    
    @GetMapping("/admin/users")
    public Result getAllUsers(HttpServletRequest request) {
        try {
            String token = request.getHeader("Authorization");
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
                Admin adminFromToken = TokenUtil.parsePayloadWithAdmin(token);
                if (adminFromToken != null) {
                    List<User> users = adminService.getAllUsers();
                    if (users != null) {
                        return Result.success(users);
                    } else {
                        return Result.error("获取用户列表失败");
                    }
                }
            }
            return Result.error("获取用户列表失败");
        } catch (Exception e) {
            log.error("获取用户列表异常", e);
            return Result.error("获取用户列表失败");
        }
    }
    
    @GetMapping("/admin/users/search")
    public Result searchUsers(@RequestParam(required = false) String username,
                             @RequestParam(required = false) String email,
                             @RequestParam(required = false) Integer status,
                             HttpServletRequest request) {
        try {
            String token = request.getHeader("Authorization");
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
                Admin adminFromToken = TokenUtil.parsePayloadWithAdmin(token);
                if (adminFromToken != null) {
                    List<User> users = adminService.getUsersByCondition(username, email, status);
                    if (users != null) {
                        return Result.success(users);
                    } else {
                        return Result.error("搜索用户失败");
                    }
                }
            }
            return Result.error("搜索用户失败");
        } catch (Exception e) {
            log.error("搜索用户异常", e);
            return Result.error("搜索用户失败");
        }
    }
    
    @PostMapping("/admin/users/{userId}/status")
    public Result updateUserStatus(@PathVariable Integer userId,
                                  @RequestParam Integer status,
                                  HttpServletRequest request) {
        try {
            String token = request.getHeader("Authorization");
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
                Admin adminFromToken = TokenUtil.parsePayloadWithAdmin(token);
                if (adminFromToken != null) {
                    boolean success = adminService.updateUserStatus(userId, status);
                    if (success) {
                        return Result.success("更新用户状态成功");
                    } else {
                        return Result.error("更新用户状态失败");
                    }
                }
            }
            return Result.error("更新用户状态失败");
        } catch (Exception e) {
            log.error("更新用户状态异常", e);
            return Result.error("更新用户状态失败");
        }
    }
    
    @DeleteMapping("/admin/users/{userId}")
    public Result deleteUser(@PathVariable Integer userId, HttpServletRequest request) {
        try {
            String token = request.getHeader("Authorization");
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
                Admin adminFromToken = TokenUtil.parsePayloadWithAdmin(token);
                if (adminFromToken != null) {
                    boolean success = adminService.deleteUser(userId);
                    if (success) {
                        return Result.success("删除用户成功");
                    } else {
                        return Result.error("删除用户失败");
                    }
                }
            }
            return Result.error("删除用户失败");
        } catch (Exception e) {
            log.error("删除用户异常", e);
            return Result.error("删除用户失败");
        }
    }
    
    @PostMapping("/admin/users")
    public Result createUser(@RequestBody User user, HttpServletRequest request) {
        try {
            String token = request.getHeader("Authorization");
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
                Admin adminFromToken = TokenUtil.parsePayloadWithAdmin(token);
                if (adminFromToken != null) {
                    boolean success = adminService.createUser(user);
                    if (success) {
                        return Result.success("创建用户成功");
                    } else {
                        return Result.error("创建用户失败，用户名可能已存在");
                    }
                }
            }
            return Result.error("创建用户失败");
        } catch (Exception e) {
            log.error("创建用户异常", e);
            return Result.error("创建用户失败");
        }
    }
    
    @PutMapping("/admin/users/{userId}")
    public Result updateUser(@PathVariable Integer userId, @RequestBody User user, HttpServletRequest request) {
        try {
            String token = request.getHeader("Authorization");
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
                Admin adminFromToken = TokenUtil.parsePayloadWithAdmin(token);
                if (adminFromToken != null) {
                    user.setUserId(userId);
                    boolean success = adminService.updateUser(user);
                    if (success) {
                        return Result.success("更新用户成功");
                    } else {
                        return Result.error("更新用户失败");
                    }
                }
            }
            return Result.error("更新用户失败");
        } catch (Exception e) {
            log.error("更新用户异常", e);
            return Result.error("更新用户失败");
        }
    }
    
    @GetMapping("/admin/admins")
    public Result getAllAdmins(HttpServletRequest request) {
        try {
            String token = request.getHeader("Authorization");
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
                Admin adminFromToken = TokenUtil.parsePayloadWithAdmin(token);
                if (adminFromToken != null) {
                    List<Admin> admins = adminService.getAllAdmins();
                    if (admins != null) {
                        // 不返回密码信息
                        admins.forEach(admin -> admin.setPassword(null));
                        return Result.success(admins);
                    } else {
                        return Result.error("获取管理员列表失败");
                    }
                }
            }
            return Result.error("获取管理员列表失败");
        } catch (Exception e) {
            log.error("获取管理员列表异常", e);
            return Result.error("获取管理员列表失败");
        }
    }
    
    @PostMapping("/admin/admins")
    public Result createAdmin(@RequestBody Admin admin, HttpServletRequest request) {
        try {
            String token = request.getHeader("Authorization");
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
                Admin adminFromToken = TokenUtil.parsePayloadWithAdmin(token);
                if (adminFromToken != null) {
                    boolean success = adminService.createAdmin(admin);
                    if (success) {
                        return Result.success("创建管理员成功");
                    } else {
                        return Result.error("创建管理员失败，用户名可能已存在");
                    }
                }
            }
            return Result.error("创建管理员失败");
        } catch (Exception e) {
            log.error("创建管理员异常", e);
            return Result.error("创建管理员失败");
        }
    }
    
    @DeleteMapping("/admin/admins/{adminId}")
    public Result deleteAdmin(@PathVariable Integer adminId, HttpServletRequest request) {
        try {
            String token = request.getHeader("Authorization");
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
                Admin adminFromToken = TokenUtil.parsePayloadWithAdmin(token);
                if (adminFromToken != null) {
                    // 不能删除自己
                    if (adminFromToken.getAdminId().equals(adminId)) {
                        return Result.error("不能删除自己的账号");
                    }
                    
                    boolean success = adminService.deleteAdmin(adminId);
                    if (success) {
                        return Result.success("删除管理员成功");
                    } else {
                        return Result.error("删除管理员失败");
                    }
                }
            }
            return Result.error("删除管理员失败");
        } catch (Exception e) {
            log.error("删除管理员异常", e);
            return Result.error("删除管理员失败");
        }
    }
    
    @GetMapping("/admin/jobs")
    public Result getAllJobs() {
        return adminService.getAllJobs();
    }

    @GetMapping("/admin/jobs/page")
    public Result getJobsPage(@RequestParam int pageNum, @RequestParam int pageSize) {
        return adminService.getJobsPage(pageNum, pageSize);
    }

    @PostMapping("/admin/jobs")
    public Result createJob(@RequestBody org.paddleproject.paddle.entity.JobFullInformation job) {
        return adminService.createJob(job);
    }

    @PutMapping("/admin/jobs")
    public Result updateJob(@RequestBody org.paddleproject.paddle.entity.JobFullInformation job) {
        return adminService.updateJob(job);
    }

    @DeleteMapping("/admin/jobs")
    public Result deleteJob(@RequestParam int id) {
        return adminService.deleteJob(id);
    }

    @GetMapping("/admin/jobs/{id:\\d+}")
    public Result getJobById(@PathVariable int id) {
        return adminService.getJobById(id);
    }

    @GetMapping("/admin/jobs/search")
    public Result searchJobs(@RequestParam(required = false) String company,
                             @RequestParam(required = false) String position,
                             @RequestParam(required = false) String skill,
                             @RequestParam int pageNum,
                             @RequestParam int pageSize) {
        return adminService.searchJobs(company, position, skill, pageNum, pageSize);
    }
}
