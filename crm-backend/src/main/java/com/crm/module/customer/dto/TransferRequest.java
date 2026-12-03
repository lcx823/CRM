package com.crm.module.customer.dto;

import lombok.Data;

import java.util.List;

@Data
public class TransferRequest {
    private Long fromUserId;
    private Long toUserId;
    private List<Long> customerIds;
    private String reason;
}
