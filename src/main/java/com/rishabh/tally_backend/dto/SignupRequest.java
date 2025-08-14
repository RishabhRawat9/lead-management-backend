package com.rishabh.tally_backend.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SignupRequest {
    @NotBlank
    private String name;
    @NotBlank
    private String password;

    private String role;
    private String loanFor;
    @NotBlank
    private String email;
    @NotBlank
    private String mobile;
    @NotBlank
    private String city;
    @NotBlank
    private String state;
    @NotBlank
    private String pin;

    private Long id;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDateTime registeredAt;

    private long adminCode;
    private String referralCode;
    private Long assignedTcp;
    private Long loanAmountRequired;
    private Long PotentialEarning;
}