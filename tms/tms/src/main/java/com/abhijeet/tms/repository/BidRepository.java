package com.abhijeet.tms.repository;

import com.abhijeet.tms.entity.Bid;
import com.abhijeet.tms.entity.BidStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface BidRepository extends JpaRepository<Bid, UUID> {
    List<Bid> findByLoad_LoadId(UUID loadId);

    List<Bid> findByTransporter_TransporterId(UUID transporterId);

    List<Bid> findByStatus(BidStatus status);

    List<Bid> findByLoad_LoadIdAndStatus(UUID loadId, BidStatus status);
}