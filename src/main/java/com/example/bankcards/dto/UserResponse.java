package com.example.bankcards.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class UserResponse {

    private Long id;
    private String username;
    private String fullName;
    private Boolean enabled;
    private List<String> roles;
}
