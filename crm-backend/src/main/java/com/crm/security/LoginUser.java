package com.crm.security;

import lombok.Data;

import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;

@Data
public class LoginUser implements Serializable {

    private Long id;
    private String username;
    private String realName;
    private Long roleId;
    private String roleCode;
    private String roleName;
    private Set<String> permissions = new HashSet<>();
}
