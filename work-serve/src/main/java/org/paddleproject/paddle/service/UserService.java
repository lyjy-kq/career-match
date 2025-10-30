package org.paddleproject.paddle.service;

import org.paddleproject.paddle.entity.User;

public interface UserService {
    String createAccount(User user);

    String login(User user);
    
    User getUserInfo(Integer userId);
    
    boolean updateUserInfo(User user);
    
    boolean updatePassword(Integer userId, String oldPassword, String newPassword);
    
    boolean updateAvatar(Integer userId, String avatar);
    
    boolean resetPassword(String email);
    
    boolean deleteAccount(Integer userId);
    
    boolean checkUsername(String username);
    
    boolean checkEmail(String email);
}
