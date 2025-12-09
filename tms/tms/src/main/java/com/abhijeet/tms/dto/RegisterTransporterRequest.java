package com.abhijeet.tms.dto;

import lombok.Data;
import java.util.Map;

@Data
public class RegisterTransporterRequest {
    private String companyName;
    private double rating;
    private Map<String, Integer> availableTrucks;
}