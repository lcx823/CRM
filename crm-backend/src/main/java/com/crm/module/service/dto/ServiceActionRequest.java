package com.crm.module.service.dto;

import lombok.Data;

@Data
public class ServiceActionRequest {
    private Long assigneeId;
    private String content;
}
