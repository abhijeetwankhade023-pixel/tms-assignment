package com.abhijeet.tms.controller;

import com.abhijeet.tms.dto.CreateLoadRequest;
import com.abhijeet.tms.dto.LoadResponse;
import com.abhijeet.tms.service.LoadService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/loads")
@RequiredArgsConstructor
public class LoadController {

    private final LoadService loadService;

    @PostMapping
    public ResponseEntity<LoadResponse> createLoad(@RequestBody CreateLoadRequest request) {
        LoadResponse response = loadService.createLoad(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<LoadResponse>> getAllLoads(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        List<LoadResponse> responses = loadService.getAllLoads(page, size);
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{loadId}")
    public ResponseEntity<LoadResponse> getLoad(@PathVariable UUID loadId) {
        LoadResponse response = loadService.getLoadById(loadId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/shipper/{shipperId}")
    public ResponseEntity<List<LoadResponse>> getLoadsByShipper(
            @PathVariable String shipperId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        List<LoadResponse> responses = loadService.getLoadsByShipper(shipperId, page, size);
        return ResponseEntity.ok(responses);
    }

    @PatchMapping("/{loadId}/cancel")
    public ResponseEntity<LoadResponse> cancelLoad(@PathVariable UUID loadId) {
        LoadResponse response = loadService.cancelLoad(loadId);
        return ResponseEntity.ok(response);
    }
}