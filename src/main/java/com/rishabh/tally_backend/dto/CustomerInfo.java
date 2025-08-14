package com.rishabh.tally_backend.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.rishabh.tally_backend.entities.TcpPartner;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CustomerInfo {
    private Long id;
    private String name;
    private String email;
    private String mobile;
    private String state;
    private String city;
    private String pin;
    private Long loanAmountRequired;
    private Long potentialEarning;
    private Long assignedTcpPartner;
    private String assignedTcpPartnerName;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime registeredAt;

    private String loanType;
    private String connected;
    private String caseStatus;

    @JsonFormat(pattern= "yyyy-MM-dd")
    private Date disbursedDate;
    private Long disbursedAmount;
    private String currentStatus;// Include basic TCP partner info
}
