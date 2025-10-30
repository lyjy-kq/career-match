package org.paddleproject.paddle.controller;

import lombok.extern.slf4j.Slf4j;
import org.paddleproject.paddle.entity.Result;
import org.paddleproject.paddle.entity.User;
import org.paddleproject.paddle.service.UserService;
import org.paddleproject.paddle.utils.TokenUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@CrossOrigin(origins="*")
@RestController
public class UserController {
    @Autowired
    UserService userService;
    
    @PostMapping("/user/register")
    public Result register(@RequestParam String username, @RequestParam String password, 
                          @RequestParam(required = false) String email,
                          @RequestParam(required = false) String phone) {
        User user = new User(username, password);
        user.setEmail(email);
        user.setPhone(phone);
        user.setAccountName(username); // 默认使用用户名作为账户名
        
        log.info("注册用户: " + user);
        String token = userService.createAccount(user);
        if(token != null) {
            Map<String, Object> data = new HashMap<>();
            data.put("token", token);
            data.put("user", user);
            return Result.success(data);
        }
        return Result.error("账号或用户名已存在");
    }
    
    @PostMapping("/user/login")
    public Result login(@RequestParam String username, @RequestParam String password) {
        log.info("登录请求 - 用户名: {}, 密码: {}", username, password);
        
        User user = new User(username, password);
        String token = userService.login(user);
        
        log.info("登录结果 - token: {}", token);
        
        if(token != null) {
            // 从token中解析用户信息
            User userFromToken = TokenUtil.parsePayloadWithUser(token);
            if(userFromToken != null) {
                // 从数据库获取完整的用户信息
                User fullUser = userService.getUserInfo(userFromToken.getUserId());
                if(fullUser != null) {
                    // 不返回密码信息
                    fullUser.setPassword(null);
                    
                    Map<String, Object> data = new HashMap<>();
                    data.put("token", token);
                    data.put("user", fullUser);
                    return Result.success(data);
                }
            }
        }
        return Result.error("账号或密码错误");
    }
    
    @PostMapping("/user/logout")
    public Result logout(HttpServletRequest request) {
        // 这里可以添加token黑名单逻辑
        // 目前简单返回成功，前端清除token即可
        return Result.success("退出登录成功");
    }
    
    @GetMapping("/user/info")
    public Result getUserInfo(HttpServletRequest request) {
        try {
            String token = request.getHeader("Authorization");
            if(token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
                User userFromToken = TokenUtil.parsePayloadWithUser(token);
                User user = userService.getUserInfo(userFromToken.getUserId());
                if(user != null) {
                    // 不返回密码信息
                    user.setPassword(null);
                    return Result.success(user);
                }
            }
            return Result.error("获取用户信息失败");
        } catch (Exception e) {
            return Result.error("获取用户信息失败");
        }
    }
    
    @PostMapping("/user/update")
    public Result updateUserInfo(@RequestBody User user, HttpServletRequest request) {
        try {
            log.info("收到用户信息更新请求: {}", user);
            
            String token = request.getHeader("Authorization");
            if(token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
                User userFromToken = TokenUtil.parsePayloadWithUser(token);
                user.setUserId(userFromToken.getUserId());
                
                log.info("开始更新用户信息 - 用户ID: {}, 用户名: {}, 账户名称: {}, 邮箱: {}, 手机: {}", 
                        user.getUserId(), user.getUsername(), user.getAccountName(), user.getEmail(), user.getPhone());
                
                boolean success = userService.updateUserInfo(user);
                if(success) {
                    log.info("用户信息更新成功 - 用户ID: {}", user.getUserId());
                    
                    // 获取更新后的用户信息
                    User updatedUser = userService.getUserInfo(user.getUserId());
                    log.info("更新后的用户信息 - 用户ID: {}, 用户名: {}, 账户名称: {}, 邮箱: {}, 手机: {}", 
                            updatedUser.getUserId(), updatedUser.getUsername(), updatedUser.getAccountName(), 
                            updatedUser.getEmail(), updatedUser.getPhone());
                    
                    return Result.success("更新成功");
                } else {
                    log.error("用户信息更新失败 - 用户ID: {}", user.getUserId());
                    return Result.error("更新失败");
                }
            }
            log.error("用户信息更新失败: 无效的token");
            return Result.error("更新失败");
        } catch (Exception e) {
            log.error("用户信息更新异常", e);
            return Result.error("更新失败: " + e.getMessage());
        }
    }
    
    @PostMapping("/user/changePassword")
    public Result changePassword(@RequestParam String oldPassword, 
                                @RequestParam String newPassword,
                                HttpServletRequest request) {
        try {
            log.info("密码修改请求 - 原密码: {}, 新密码: {}", oldPassword, newPassword);
            
            String token = request.getHeader("Authorization");
            log.info("授权头: {}", token);
            
            if(token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
                User userFromToken = TokenUtil.parsePayloadWithUser(token);
                log.info("从Token解析的用户: {}", userFromToken);
                
                boolean success = userService.updatePassword(userFromToken.getUserId(), oldPassword, newPassword);
                log.info("密码修改结果: {}", success);
                
                if(success) {
                    return Result.success("密码修改成功");
                } else {
                    return Result.error("密码修改失败，请确认原密码是否正确");
                }
            }
            return Result.error("密码修改失败");
        } catch (Exception e) {
            log.error("密码修改异常: ", e);
            return Result.error("密码修改失败");
        }
    }
    
    @PostMapping("/user/updateAvatar")
    public Result updateAvatar(@RequestBody Map<String, String> requestBody, HttpServletRequest request) {
        try {
            String avatar = requestBody.get("avatar");
            log.info("收到头像更新请求，头像数据长度: {}", avatar != null ? avatar.length() : 0);
            
            String token = request.getHeader("Authorization");
            if(token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
                User userFromToken = TokenUtil.parsePayloadWithUser(token);
                
                // 检查头像数据是否过长 - 增加限制到10MB
                if (avatar != null && avatar.length() > 10 * 1024 * 1024) {
                    log.warn("头像数据过大: {} 字节", avatar.length());
                    return Result.error("头像数据过大，请上传小于10MB的图片");
                }
                
                boolean success = userService.updateAvatar(userFromToken.getUserId(), avatar);
                if(success) {
                    log.info("用户 {} 头像更新成功", userFromToken.getUserId());
                    return Result.success("头像更新成功");
                } else {
                    log.error("用户 {} 头像更新失败", userFromToken.getUserId());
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
    
    @PostMapping("/user/resetPassword")
    public Result resetPassword(@RequestParam String email) {
        boolean success = userService.resetPassword(email);
        if(success) {
            return Result.success("密码重置成功，新密码已发送到您的邮箱");
        }
        return Result.error("邮箱不存在或重置失败");
    }
    
    @PostMapping("/user/delete")
    public Result deleteAccount(HttpServletRequest request) {
        try {
            String token = request.getHeader("Authorization");
            if(token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
                User userFromToken = TokenUtil.parsePayloadWithUser(token);
                boolean success = userService.deleteAccount(userFromToken.getUserId());
                if(success) {
                    return Result.success("账户删除成功");
                }
            }
            return Result.error("账户删除失败");
        } catch (Exception e) {
            return Result.error("账户删除失败");
        }
    }
    
    @GetMapping("/user/checkUsername")
    public Result checkUsername(@RequestParam String username) {
        boolean available = userService.checkUsername(username);
        Map<String, Object> data = new HashMap<>();
        data.put("available", available);
        return Result.success(data);
    }
    
    @GetMapping("/user/checkEmail")
    public Result checkEmail(@RequestParam String email) {
        boolean available = userService.checkEmail(email);
        Map<String, Object> data = new HashMap<>();
        data.put("available", available);
        return Result.success(data);
    }
}
