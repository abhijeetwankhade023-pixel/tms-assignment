package com.abhijeet.tms.service;

import com.abhijeet.tms.dto.SubmitBidRequest;
import com.abhijeet.tms.dto.BidResponse;
import com.abhijeet.tms.entity.*;
import com.abhijeet.tms.exception.BusinessRuleException;
import com.abhijeet.tms.exception.ResourceNotFoundException;
import com.abhijeet.tms.repository.BidRepository;
import com.abhijeet.tms.repository.LoadRepository;
import com.abhijeet.tms.repository.TransporterRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class BidService {

    private final BidRepository bidRepository;
    private final LoadRepository loadRepository;
    private final TransporterRepository transporterRepository;

    public BidResponse submitBid(SubmitBidRequest request) {
        System.out.println("DEBUG: Starting submitBid with request: " + request);


        Load load = loadRepository.findById(request.getLoadId())
                .orElseThrow(() -> new ResourceNotFoundException("Load not found with ID: " + request.getLoadId()));
        System.out.println("DEBUG: Found load: " + load.getLoadId());


        Transporter transporter = transporterRepository.findById(request.getTransporterId())
                .orElseThrow(() -> new ResourceNotFoundException("Transporter not found with ID: " + request.getTransporterId()));
        System.out.println("DEBUG: Found transporter: " + transporter.getTransporterId());


        if (load.getStatus() == LoadStatus.CANCELLED || load.getStatus() == LoadStatus.BOOKED) {
            throw new BusinessRuleException("Cannot bid on " + load.getStatus() + " load");
        }


        Integer availableCount = transporter.getAvailableTrucks().get(load.getTruckType());
        System.out.println("DEBUG: Available trucks: " + availableCount + ", Requested: " + request.getTrucksOffered());

        if (availableCount == null || availableCount < request.getTrucksOffered()) {
            throw new BusinessRuleException("Insufficient trucks available. Available: " +
                    (availableCount != null ? availableCount : 0) + ", Requested: " + request.getTrucksOffered());
        }


        Bid bid = new Bid();
        bid.setLoad(load);
        bid.setTransporter(transporter);
        bid.setProposedRate(request.getProposedRate());
        bid.setTrucksOffered(request.getTrucksOffered());
        bid.setStatus(BidStatus.PENDING);
        bid.setSubmittedAt(LocalDateTime.now());


        if (load.getStatus() == LoadStatus.POSTED) {
            load.setStatus(LoadStatus.OPEN_FOR_BIDS);
            loadRepository.save(load);
            System.out.println("DEBUG: Updated load status to OPEN_FOR_BIDS");
        }


        bid = bidRepository.save(bid);
        System.out.println("DEBUG: Bid saved with ID: " + bid.getBidId());

        return convertToResponse(bid);
    }

    public List<BidResponse> getBidsByLoadId(UUID loadId) {
        List<Bid> bids = bidRepository.findByLoad_LoadId(loadId);
        return bids.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    public BidResponse getBidById(UUID bidId) {
        Bid bid = bidRepository.findById(bidId)
                .orElseThrow(() -> new ResourceNotFoundException("Bid not found with ID: " + bidId));
        return convertToResponse(bid);
    }

    public BidResponse rejectBid(UUID bidId) {
        Bid bid = bidRepository.findById(bidId)
                .orElseThrow(() -> new ResourceNotFoundException("Bid not found with ID: " + bidId));

        if (bid.getStatus() == BidStatus.ACCEPTED) {
            throw new BusinessRuleException("Cannot reject an ACCEPTED bid");
        }

        bid.setStatus(BidStatus.REJECTED);
        bid = bidRepository.save(bid);
        return convertToResponse(bid);
    }

    private BidResponse convertToResponse(Bid bid) {
        BidResponse response = new BidResponse();
        response.setBidId(bid.getBidId());
        response.setLoadId(bid.getLoad().getLoadId());
        response.setTransporterId(bid.getTransporter().getTransporterId());
        response.setProposedRate(bid.getProposedRate());
        response.setTrucksOffered(bid.getTrucksOffered());
        response.setStatus(bid.getStatus().name());
        response.setSubmittedAt(bid.getSubmittedAt());
        return response;
    }
}