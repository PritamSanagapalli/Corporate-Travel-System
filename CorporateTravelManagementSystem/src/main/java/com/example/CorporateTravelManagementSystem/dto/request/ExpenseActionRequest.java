package com.example.CorporateTravelManagementSystem.dto.request;

import lombok.Data;

@Data
public class ExpenseActionRequest {
    private Long verifierId;
    private String remarks;
}
