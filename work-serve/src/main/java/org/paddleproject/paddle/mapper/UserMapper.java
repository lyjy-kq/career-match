package org.paddleproject.paddle.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.paddleproject.paddle.entity.User;

@Mapper
public interface UserMapper {
    void insertUser(User user);

    User getByUsernameAndPw(User user);

    User getByUsername(User user);
    
    User getById(Integer userId);
    
    void updateUser(User user);
    
    void updatePassword(User user);
    
    void updateAvatar(User user);
    
    User getByEmail(String email);
    
    void deleteUser(Integer userId);
    
    // 获取用户总数
    Long getUserCount();
}
