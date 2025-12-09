package com.abhijeet.tms.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CreateLoadRequest {
    private String shipperId;
    private String loadingCity;
    private String unloadingCity;
    private LocalDateTime loadingDate;
    private String productType;
    private double weight;
    private String weightUnit;
    private String truckType;
    private int noOfTrucks;
}