package com.crm.module.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("sys_user")
public class SysUser {
    private Long id;
    private String username;
    private String password;
    private String realName;
    private Long roleId;
    private String phone;
    private String email;
    private Integer status;
    private LocalDateTime createdAt;

    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private String roleName;
    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private String roleCode;
}
