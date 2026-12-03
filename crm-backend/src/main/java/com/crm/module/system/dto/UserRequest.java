package com.crm.module.system.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class UserRequest {
    private Long id;
    @NotBlank(message = "请输入登录账号")
    private String username;
    @NotBlank(message = "请输入员工姓名")
    private String realName;
    private String password;
    private Long roleId;
    private String phone;
    private String email;
    private Integer status;
}
