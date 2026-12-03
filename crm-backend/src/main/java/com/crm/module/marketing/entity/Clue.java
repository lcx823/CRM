package com.crm.module.marketing.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("crm_clue")
public class Clue {
    private Long id;
    private String name;
    private String company;
    private String phone;
    private String source;
    private String status;
    private Long ownerId;
    private String remark;
    private Long customerId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @TableField(exist = false)
    private String ownerName;
}
