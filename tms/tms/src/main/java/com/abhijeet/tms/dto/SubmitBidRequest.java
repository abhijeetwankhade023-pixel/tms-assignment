package com.abhijeet.tms.dto;

import lombok.Data;
import java.util.UUID;

@Data
public class SubmitBidRequest {
    private UUID loadId;
    private UUID transporterId;
    private double proposedRate;
    private int trucksOffered;
}