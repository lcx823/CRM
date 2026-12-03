package com.crm.module.customer.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("crm_follow_record")
public class FollowRecord {
    private Long id;
    private Long customerId;
    private String content;
    private String followType;
    private LocalDateTime followTime;
    private Long userId;

    @TableField(exist = false)
    private String userName;
}
