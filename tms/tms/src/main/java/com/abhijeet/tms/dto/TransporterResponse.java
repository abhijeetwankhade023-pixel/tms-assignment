package com.abhijeet.tms.dto;

import lombok.Data;
import java.util.Map;
import java.util.UUID;

@Data
public class TransporterResponse {
    private UUID transporterId;
    private String companyName;
    private double rating;
    private Map<String, Integer> availableTrucks;
}