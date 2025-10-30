package org.paddleproject.paddle.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class User {
    private Integer userId;
    private String username;
    private String password;
    private String accountName;
    private String email;
    
    // 头像字段，存储Base64编码的图片数据，数据库中应使用TEXT或LONGTEXT类型
    private String avatar;
    
    private String phone;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Integer status; // 0:禁用 1:正常

    public User() {
    }

    public User(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public User(String username, String password, String accountName) {
        this.username = username;
        this.password = password;
        this.accountName = accountName;
    }

    public User(Integer userId, String username, String password, String accountName) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.accountName = accountName;
    }

    public User(Integer userId, String username, String password, String accountName, String email, String avatar, String phone) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.accountName = accountName;
        this.email = email;
        this.avatar = avatar;
        this.phone = phone;
    }
}
