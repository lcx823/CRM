package com.crm.module.service.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("crm_service_log")
public class ServiceLog {
    private Long id;
    private Long serviceId;
    private String logAction;
    private String fromStatus;
    private String toStatus;
    private Long operatorId;
    private String content;
    private LocalDateTime createdAt;

    @TableField(exist = false)
    private String operatorName;
}
