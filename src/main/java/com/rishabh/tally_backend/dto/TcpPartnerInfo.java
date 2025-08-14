package com.rishabh.tally_backend.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TcpPartnerInfo {
    private Long id;
    private String name;
    private String email;
    private String mobile;
    private String state;
    private String city;
    private String pin;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime registeredAt;

    // Statistics
    private Long referredCount;
    private String referralCode;

    private Integer totalLeads;
    private Integer connectedLeads;
    private Integer followUpLeads;
    private Integer disbursedCases;
    private Long disbursedAmount;
    private Integer rejectedCases;
    private Integer documentPendingCases;
    private Integer sentToLenderCases;
}