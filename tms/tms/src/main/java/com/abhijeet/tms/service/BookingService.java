package com.abhijeet.tms.service;

import com.abhijeet.tms.dto.CreateBookingRequest;
import com.abhijeet.tms.dto.BookingResponse;
import com.abhijeet.tms.entity.*;
import com.abhijeet.tms.exception.BusinessRuleException;
import com.abhijeet.tms.exception.ResourceNotFoundException;
import com.abhijeet.tms.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class BookingService {

    private final BookingRepository bookingRepository;
    private final BidRepository bidRepository;
    private final LoadRepository loadRepository;
    private final TransporterRepository transporterRepository;

    public BookingResponse createBooking(CreateBookingRequest request) {
        try {

            Bid bid = bidRepository.findById(request.getBidId())
                    .orElseThrow(() -> new ResourceNotFoundException("Bid not found"));


            if (bid.getStatus() != BidStatus.PENDING) {
                throw new BusinessRuleException("Bid is not in PENDING status");
            }

            Load load = bid.getLoad();
            Transporter transporter = bid.getTransporter();


            if (load.getStatus() == LoadStatus.CANCELLED) {
                throw new BusinessRuleException("Load is CANCELLED");
            }


            Integer availableTrucks = transporter.getAvailableTrucks().get(load.getTruckType());
            if (availableTrucks == null || availableTrucks < request.getAllocatedTrucks()) {
                throw new BusinessRuleException("Insufficient trucks available");
            }


            Booking booking = new Booking();
            booking.setLoad(load);
            booking.setBid(bid);
            booking.setTransporter(transporter);
            booking.setAllocatedTrucks(request.getAllocatedTrucks());
            booking.setFinalRate(request.getFinalRate());
            booking.setStatus(BookingStatus.CONFIRMED);
            booking.setBookedAt(LocalDateTime.now());


            bid.setStatus(BidStatus.ACCEPTED);
            bidRepository.save(bid);


            transporter.getAvailableTrucks().put(
                    load.getTruckType(),
                    availableTrucks - request.getAllocatedTrucks()
            );
            transporterRepository.save(transporter);


            int totalAllocated = bookingRepository.findByLoad_LoadId(load.getLoadId())
                    .stream()
                    .mapToInt(Booking::getAllocatedTrucks)
                    .sum() + request.getAllocatedTrucks();

            if (totalAllocated >= load.getNoOfTrucks()) {
                load.setStatus(LoadStatus.BOOKED);
                loadRepository.save(load);
            }


            booking = bookingRepository.save(booking);
            return convertToResponse(booking);

        } catch (ObjectOptimisticLockingFailureException e) {
            throw new BusinessRuleException("Load was modified by another transaction. Please try again.");
        }
    }

    public BookingResponse getBookingById(UUID bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
        return convertToResponse(booking);
    }

    public BookingResponse cancelBooking(UUID bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new BusinessRuleException("Booking is already CANCELLED");
        }


        Transporter transporter = booking.getTransporter();
        Load load = booking.getLoad();

        Integer currentTrucks = transporter.getAvailableTrucks().get(load.getTruckType());
        transporter.getAvailableTrucks().put(
                load.getTruckType(),
                currentTrucks + booking.getAllocatedTrucks()
        );
        transporterRepository.save(transporter);


        booking.setStatus(BookingStatus.CANCELLED);
        booking = bookingRepository.save(booking);

        return convertToResponse(booking);
    }

    private BookingResponse convertToResponse(Booking booking) {
        BookingResponse response = new BookingResponse();
        response.setBookingId(booking.getBookingId());
        response.setLoadId(booking.getLoad().getLoadId());
        response.setBidId(booking.getBid().getBidId());
        response.setTransporterId(booking.getTransporter().getTransporterId());
        response.setAllocatedTrucks(booking.getAllocatedTrucks());
        response.setFinalRate(booking.getFinalRate());
        response.setStatus(booking.getStatus().name());
        response.setBookedAt(booking.getBookedAt());
        return response;
    }
}