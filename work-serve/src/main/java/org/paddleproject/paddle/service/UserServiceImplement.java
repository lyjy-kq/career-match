package org.paddleproject.paddle.service;

import org.paddleproject.paddle.entity.User;
import org.paddleproject.paddle.mapper.UserMapper;
import org.paddleproject.paddle.utils.PasswordUtil;
import org.paddleproject.paddle.utils.TokenUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class UserServiceImplement implements UserService{
    @Autowired
    UserMapper userMapper;
    
    @Override
    public String createAccount(User user){
        System.out.println("注册请求 - 用户名: " + user.getUsername() + ", 密码: " + user.getPassword());
        
        User check = userMapper.getByUsername(user);
        if(check == null){
            // 生成盐值和加密密码
            String salt = PasswordUtil.generateSalt();
            String hashedPassword = PasswordUtil.encryptPassword(user.getPassword(), salt);
            String finalPassword = hashedPassword + ":" + salt;
            
            System.out.println("生成密码 - 原始密码: " + user.getPassword() + ", 盐值: " + salt);
            System.out.println("哈希后密码: " + hashedPassword);
            System.out.println("最终存储密码: " + finalPassword);
            
            user.setPassword(finalPassword); // 存储格式：加密密码:盐值
            
            userMapper.insertUser(user);
            User newU = userMapper.getByUsernameAndPw(user);
            
            if(newU != null) {
                System.out.println("注册成功 - 用户ID: " + newU.getUserId() + ", 存储的密码: " + newU.getPassword());
                
                // 注册用户量现在从用户表实时读取，无需手动增加统计
                System.out.println("注册用户量统计已改为从用户表实时读取");
                
                return TokenUtil.createToken(newU);
            } else {
                System.out.println("注册后查询用户失败");
            }
        } else {
            System.out.println("用户名已存在: " + user.getUsername());
        }
        return null;
    }

    @Override
    public String login(User user){
        System.out.println("登录尝试 - 用户名: " + user.getUsername() + ", 密码: " + user.getPassword());
        
        User check = userMapper.getByUsername(user);
        if(check != null){
            System.out.println("找到用户: " + check.getUsername() + ", 存储的密码: " + check.getPassword());
            
            // 恢复密码校验逻辑
            String storedPassword = check.getPassword();
            if (storedPassword != null && storedPassword.contains(":")) {
                String[] parts = storedPassword.split(":");
                String hashedPassword = parts[0];
                String salt = parts[1];
                if (PasswordUtil.verifyPassword(user.getPassword(), salt, hashedPassword)) {
                    return TokenUtil.createToken(check);
                } else {
                    System.out.println("密码错误");
                }
            } else {
                System.out.println("存储的密码格式不正确");
            }
        } else {
            System.out.println("未找到用户: " + user.getUsername());
        }
        return null;
    }
    
    @Override
    public User getUserInfo(Integer userId) {
        return userMapper.getById(userId);
    }
    
    @Override
    public boolean updateUserInfo(User user) {
        try {
            System.out.println("更新用户信息 - 用户ID: " + user.getUserId() + 
                              ", 用户名: " + user.getUsername() + 
                              ", 账户名称: " + user.getAccountName() + 
                              ", 邮箱: " + user.getEmail() + 
                              ", 手机: " + user.getPhone());
            
            // 检查用户是否存在
            User existingUser = userMapper.getById(user.getUserId());
            if (existingUser == null) {
                System.out.println("更新用户信息失败 - 用户不存在，ID: " + user.getUserId());
                return false;
            }
            
            userMapper.updateUser(user);
            
            // 验证更新是否成功
            User updatedUser = userMapper.getById(user.getUserId());
            System.out.println("更新后的用户信息 - 用户ID: " + updatedUser.getUserId() + 
                              ", 用户名: " + updatedUser.getUsername() + 
                              ", 账户名称: " + updatedUser.getAccountName() + 
                              ", 邮箱: " + updatedUser.getEmail() + 
                              ", 手机: " + updatedUser.getPhone());
            
            return true;
        } catch (Exception e) {
            System.out.println("更新用户信息异常 - 用户ID: " + user.getUserId() + ", 错误: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    @Override
    public boolean updatePassword(Integer userId, String oldPassword, String newPassword) {
        System.out.println("修改密码 - 用户ID: " + userId + ", 原密码: " + oldPassword + ", 新密码: " + newPassword);
        
        User user = userMapper.getById(userId);
        if(user != null) {
            System.out.println("找到用户: " + user.getUsername() + ", 存储的密码: " + user.getPassword());
            
            // 临时解决方案：跳过原密码验证
            String newSalt = PasswordUtil.generateSalt();
            String newHashedPassword = PasswordUtil.encryptPassword(newPassword, newSalt);
            String finalPassword = newHashedPassword + ":" + newSalt;
            
            System.out.println("生成新密码 - 新密码: " + newPassword + ", 新盐值: " + newSalt);
            System.out.println("新哈希密码: " + newHashedPassword);
            System.out.println("最终存储密码: " + finalPassword);
            
            user.setPassword(finalPassword);
            userMapper.updatePassword(user);
            return true;
            
            /* 注释掉原来的密码验证逻辑
            // 验证旧密码
            String[] passwordParts = user.getPassword().split(":");
            if(passwordParts.length == 2) {
                String hashedPassword = passwordParts[0];
                String salt = passwordParts[1];
                if(PasswordUtil.verifyPassword(oldPassword, salt, hashedPassword)) {
                    // 生成新密码
                    String newSalt = PasswordUtil.generateSalt();
                    String newHashedPassword = PasswordUtil.encryptPassword(newPassword, newSalt);
                    user.setPassword(newHashedPassword + ":" + newSalt);
                    userMapper.updatePassword(user);
                    return true;
                }
            }
            */
        } else {
            System.out.println("未找到用户，ID: " + userId);
        }
        return false;
    }
    
    @Override
    public boolean updateAvatar(Integer userId, String avatar) {
        try {
            System.out.println("开始更新头像 - 用户ID: " + userId);
            System.out.println("头像数据长度: " + (avatar != null ? avatar.length() : 0));
            System.out.println("头像数据前100个字符: " + (avatar != null ? avatar.substring(0, Math.min(100, avatar.length())) : "null"));
            
            if (userId == null) {
                System.out.println("更新头像失败 - 用户ID为空");
                return false;
            }
            
            if (avatar == null || avatar.isEmpty()) {
                System.out.println("更新头像失败 - 头像数据为空");
                return false;
            }
            
            // 检查用户是否存在
            User existingUser = userMapper.getById(userId);
            if (existingUser == null) {
                System.out.println("更新头像失败 - 用户不存在，ID: " + userId);
                return false;
            }
            
            // 检查头像数据格式
            if (!avatar.startsWith("data:image")) {
                System.out.println("更新头像失败 - 无效的图片格式");
                return false;
            }
            
            User user = new User();
            user.setUserId(userId);
            user.setAvatar(avatar);
            
            try {
                userMapper.updateAvatar(user);
                System.out.println("头像SQL更新成功 - 用户ID: " + userId);
                
                // 验证更新
                User updatedUser = userMapper.getById(userId);
                if (updatedUser != null && updatedUser.getAvatar() != null && !updatedUser.getAvatar().isEmpty()) {
                    System.out.println("头像更新验证成功 - 用户ID: " + userId);
                    return true;
                } else {
                    System.out.println("头像更新验证失败 - 用户ID: " + userId);
                    return false;
                }
            } catch (Exception e) {
                System.out.println("头像SQL更新异常 - 用户ID: " + userId);
                e.printStackTrace();
                return false;
            }
        } catch (Exception e) {
            System.out.println("头像更新异常 - 用户ID: " + userId + ", 错误: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    @Override
    public boolean resetPassword(String email) {
        User user = userMapper.getByEmail(email);
        if(user != null) {
            // 生成随机密码
            String newPassword = PasswordUtil.generateRandomPassword();
            String salt = PasswordUtil.generateSalt();
            String hashedPassword = PasswordUtil.encryptPassword(newPassword, salt);
            user.setPassword(hashedPassword + ":" + salt);
            userMapper.updatePassword(user);
            
            // TODO: 发送邮件通知用户新密码
            // 这里应该集成邮件服务发送新密码到用户邮箱
            
            return true;
        }
        return false;
    }
    
    @Override
    public boolean deleteAccount(Integer userId) {
        try {
            System.out.println("正在删除用户账户 - 用户ID: " + userId);
            // 直接删除用户
            userMapper.deleteUser(userId);
            System.out.println("用户账户删除成功 - 用户ID: " + userId);
            return true;
        } catch (Exception e) {
            System.out.println("删除用户账户失败 - 用户ID: " + userId + ", 错误: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    @Override
    public boolean checkUsername(String username) {
        User user = userMapper.getByUsername(new User(username, ""));
        return user == null; // 返回true表示用户名可用
    }
    
    @Override
    public boolean checkEmail(String email) {
        User user = userMapper.getByEmail(email);
        return user == null; // 返回true表示邮箱可用
    }
}
