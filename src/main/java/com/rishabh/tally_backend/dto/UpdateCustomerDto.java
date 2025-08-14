package com.rishabh.tally_backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UpdateCustomerDto {
    private String loanType;
    private String connected;
    private String caseStatus;
    private Date disbursedDate;
    private Long disbursedAmount;
    private String currentStatus;
    private Long id;
    private String email;
    private String name;
    private String mobile;

    private String city;

    private String state;

    private String pin;
    private Long loanAmountRequired;

}
