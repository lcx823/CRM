package com.crm.module.marketing.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("crm_opportunity")
public class Opportunity {
    private Long id;
    private String subject;
    private Long customerId;
    private String source;
    private BigDecimal amount;
    private Integer probability;
    private Long ownerId;
    private String stage;
    private LocalDate expectedDate;
    private String remark;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @TableField(exist = false)
    private String customerName;
    @TableField(exist = false)
    private String ownerName;
}
