package com.abhijeet.tms.service;

import com.abhijeet.tms.dto.RegisterTransporterRequest;
import com.abhijeet.tms.dto.TransporterResponse;
import com.abhijeet.tms.entity.Transporter;
import com.abhijeet.tms.exception.BusinessRuleException;
import com.abhijeet.tms.exception.ResourceNotFoundException;
import com.abhijeet.tms.repository.TransporterRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class TransporterService {

    private final TransporterRepository transporterRepository;

    public TransporterResponse registerTransporter(RegisterTransporterRequest request) {
        if (transporterRepository.existsByCompanyName(request.getCompanyName())) {
            throw new BusinessRuleException("Transporter with this company name already exists");
        }

        if (request.getRating() < 1 || request.getRating() > 5) {
            throw new BusinessRuleException("Rating must be between 1 and 5");
        }

        Transporter transporter = new Transporter();
        transporter.setCompanyName(request.getCompanyName());
        transporter.setRating(request.getRating());
        transporter.setAvailableTrucks(request.getAvailableTrucks());

        transporter = transporterRepository.save(transporter);
        return convertToResponse(transporter);
    }

    public TransporterResponse getTransporterById(UUID transporterId) {
        Transporter transporter = transporterRepository.findById(transporterId)
                .orElseThrow(() -> new ResourceNotFoundException("Transporter not found with ID: " + transporterId));
        return convertToResponse(transporter);
    }

    public TransporterResponse updateTrucks(UUID transporterId, String truckType, Integer count) {
        Transporter transporter = transporterRepository.findById(transporterId)
                .orElseThrow(() -> new ResourceNotFoundException("Transporter not found with ID: " + transporterId));

        if (count < 0) {
            throw new BusinessRuleException("Truck count cannot be negative");
        }

        transporter.getAvailableTrucks().put(truckType, count);
        transporter = transporterRepository.save(transporter);
        return convertToResponse(transporter);
    }

    private TransporterResponse convertToResponse(Transporter transporter) {
        TransporterResponse response = new TransporterResponse();
        response.setTransporterId(transporter.getTransporterId());
        response.setCompanyName(transporter.getCompanyName());
        response.setRating(transporter.getRating());
        response.setAvailableTrucks(transporter.getAvailableTrucks());
        return response;
    }
}