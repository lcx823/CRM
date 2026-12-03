package com.crm.module.customer.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.time.LocalDateTime;

@Data
public class FollowRequest {
    /** 由路径参数 /customers/{id}/follows 注入 */
    private Long customerId;
    @NotBlank(message = "请填写跟进内容")
    private String content;
    private String followType;
    private LocalDateTime followTime;
}
