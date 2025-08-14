package com.rishabh.tally_backend.dto;

import com.rishabh.tally_backend.entities.User;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LoginResponse {
    private String token;
    private User user;
}