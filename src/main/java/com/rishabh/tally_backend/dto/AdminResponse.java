package com.rishabh.tally_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AdminResponse {
    private List<CustomerInfo> customers;
    private List<TcpPartnerInfo> partners;
    private String message;
}
