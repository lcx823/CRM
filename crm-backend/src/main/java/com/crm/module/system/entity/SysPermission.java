package com.crm.module.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("sys_permission")
public class SysPermission {
    private Long id;
    private String permName;
    private String permCode;
    private String module;
}
