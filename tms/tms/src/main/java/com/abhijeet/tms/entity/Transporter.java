package com.abhijeet.tms.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "transporters")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Transporter {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID transporterId;

    @Column(nullable = false, unique = true)
    private String companyName;

    @Column(nullable = false)
    private double rating = 3.0; // Default rating

    @ElementCollection
    @CollectionTable(
            name = "transporter_trucks",
            joinColumns = @JoinColumn(name = "transporter_id")
    )
    @MapKeyColumn(name = "truck_type")
    @Column(name = "truck_count")
    private Map<String, Integer> availableTrucks = new HashMap<>();
}
