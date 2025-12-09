package com.abhijeet.tms.repository;

import com.abhijeet.tms.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface BookingRepository extends JpaRepository<Booking, UUID> {
    List<Booking> findByLoad_LoadId(UUID loadId);

    List<Booking> findByTransporter_TransporterId(UUID transporterId);
}