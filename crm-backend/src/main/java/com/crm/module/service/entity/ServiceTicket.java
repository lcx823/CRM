package com.crm.module.service.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("crm_service")
public class ServiceTicket {
    private Long id;
    private String title;
    private Long customerId;
    private String serviceType;
    private String priority;
    private Long creatorId;
    private Long assigneeId;
    private String status;
    private String description;
    private String processResult;
    private LocalDateTime createdAt;
    private LocalDateTime assignedAt;
    private LocalDateTime processedAt;
    private LocalDateTime archivedAt;

    @TableField(exist = false)
    private String customerName;
    @TableField(exist = false)
    private String creatorName;
    @TableField(exist = false)
    private String assigneeName;
}
