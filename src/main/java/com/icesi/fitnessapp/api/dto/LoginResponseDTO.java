package com.icesi.fitnessapp.api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.util.Date;
import java.util.List;

@Data
@AllArgsConstructor
public class LoginResponseDTO {
    private String token;
    private String email;
    private List<String> roles;
    private Date issuedAt;
    private Date expiration;
}
