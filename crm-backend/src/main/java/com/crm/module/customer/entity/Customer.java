package com.crm.module.customer.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("crm_customer")
public class Customer {
    private Long id;
    private String name;
    private String customerLevel;
    private String industry;
    private String phone;
    private String email;
    private String address;
    private Long ownerId;
    private String status;
    private String remark;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @TableField(exist = false)
    private String ownerName;
}
