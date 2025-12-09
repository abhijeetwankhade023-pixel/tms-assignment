package com.abhijeet.tms.controller;

import com.abhijeet.tms.dto.SubmitBidRequest;
import com.abhijeet.tms.dto.BidResponse;
import com.abhijeet.tms.service.BidService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/bids")
@RequiredArgsConstructor
public class BidController {

    private final BidService bidService;

    @PostMapping
    public ResponseEntity<BidResponse> submitBid(@RequestBody SubmitBidRequest request) {
        BidResponse response = bidService.submitBid(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<BidResponse>> getBidsByLoadId(@RequestParam UUID loadId) {
        List<BidResponse> responses = bidService.getBidsByLoadId(loadId);
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{bidId}")
    public ResponseEntity<BidResponse> getBid(@PathVariable UUID bidId) {
        BidResponse response = bidService.getBidById(bidId);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{bidId}/reject")
    public ResponseEntity<BidResponse> rejectBid(@PathVariable UUID bidId) {
        BidResponse response = bidService.rejectBid(bidId);
        return ResponseEntity.ok(response);
    }
}