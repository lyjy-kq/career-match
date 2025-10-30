package org.paddleproject.paddle.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Admin {
    private Integer adminId;
    private String username;
    private String password;
    private String realName;
    private String email;
    private String phone;
    private String avatar; // 头像字段
    private String role; // 角色：admin
    private Integer status; // 0:禁用 1:正常
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private LocalDateTime lastLoginTime;

    public Admin() {
    }

    public Admin(String username, String password) {
        this.username = username;
        this.password = password;
        this.role = "admin"; // 默认角色
    }

    public Admin(String username, String password, String realName) {
        this.username = username;
        this.password = password;
        this.realName = realName;
        this.role = "admin"; // 默认角色
    }

    public Admin(Integer adminId, String username, String password, String realName, String email, String phone) {
        this.adminId = adminId;
        this.username = username;
        this.password = password;
        this.realName = realName;
        this.email = email;
        this.phone = phone;
        this.role = "admin"; // 默认角色
    }
}
