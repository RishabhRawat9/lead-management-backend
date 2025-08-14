package com.rishabh.tally_backend.dto;

import com.rishabh.tally_backend.entities.Customer;
import com.rishabh.tally_backend.entities.TcpPartner;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AuthResponse {
    public String role;
    private String token;
    private TcpPartnerInfo partnerInfo; // For TCP partners
    private CustomerInfo customerInfo; // For customers
 private List<TcpPartnerInfo> partners; // For TCP partners
    private List<CustomerInfo> customers; // For customers


}
