package com.abhijeet.tms.dto;

import lombok.Data;
import java.util.UUID;

@Data
public class CreateBookingRequest {
    private UUID bidId;
    private int allocatedTrucks;
    private double finalRate;
}