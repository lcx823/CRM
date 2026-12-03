package com.crm.module.customer.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("crm_transfer_log")
public class TransferLog {
    private Long id;
    private Long customerId;
    private Long fromUserId;
    private Long toUserId;
    private Long operatorId;
    private LocalDateTime transferTime;
    private String reason;

    @TableField(exist = false)
    private String customerName;
    @TableField(exist = false)
    private String fromUserName;
    @TableField(exist = false)
    private String toUserName;
}
