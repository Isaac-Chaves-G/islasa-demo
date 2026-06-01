package com.icesi.fitnessapp.api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.Instant;

@Data
@AllArgsConstructor
public class ActivityMessageDTO {
    private String type;
    private String message;
    private String timestamp;
}
