package com.abhijeet.tms.controller;

import com.abhijeet.tms.dto.RegisterTransporterRequest;
import com.abhijeet.tms.dto.TransporterResponse;
import com.abhijeet.tms.service.TransporterService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/transporters")
@RequiredArgsConstructor
public class TransporterController {

    private final TransporterService transporterService;

    @PostMapping
    public ResponseEntity<TransporterResponse> registerTransporter(
            @RequestBody RegisterTransporterRequest request) {
        TransporterResponse response = transporterService.registerTransporter(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/{transporterId}")
    public ResponseEntity<TransporterResponse> getTransporter(@PathVariable UUID transporterId) {
        TransporterResponse response = transporterService.getTransporterById(transporterId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{transporterId}/trucks")
    public ResponseEntity<TransporterResponse> updateTrucks(
            @PathVariable UUID transporterId,
            @RequestParam String truckType,
            @RequestParam Integer count) {
        TransporterResponse response = transporterService.updateTrucks(transporterId, truckType, count);
        return ResponseEntity.ok(response);
    }
}