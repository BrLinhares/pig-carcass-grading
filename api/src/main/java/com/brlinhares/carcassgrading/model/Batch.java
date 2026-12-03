package com.brlinhares.carcassgrading.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Batch (lote): one truckload from one farm, received with one GTA (RF06, RF09). */
@Entity
@Table(name = "batches")
@Getter
@Setter
@NoArgsConstructor
public class Batch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "number", nullable = false, length = 30, unique = true)
    private String number;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "farm_id")
    private Farm farm;

    @Column(name = "gta", nullable = false, length = 50)
    private String gta;

    @Column(name = "batch_date", nullable = false)
    private LocalDate date;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "technical_manager_id")
    private User technicalManager;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "inspector_id")
    private User inspector;

    @Column(name = "load_size", nullable = false)
    private Integer loadSize;

    @Column(name = "sample_size")
    private Integer sampleSize;

    @Column(name = "load_number", length = 30)
    private String loadNumber;

    @Column(name = "truck_plate", length = 10)
    private String truckPlate;

    @Column(name = "driver", length = 150)
    private String driver;

    @Column(name = "departure_time")
    private OffsetDateTime departureTime;

    @Column(name = "arrival_time")
    private OffsetDateTime arrivalTime;

    @Column(name = "loading_number", length = 30)
    private String loadingNumber;

    @Column(name = "unloading_time")
    private OffsetDateTime unloadingTime;

    @Column(name = "travel_time_minutes")
    private Integer travelTimeMinutes;

    @Column(name = "transport_notes", columnDefinition = "text")
    private String transportNotes;

    @Column(name = "slaughter_start")
    private OffsetDateTime slaughterStart;

    @Column(name = "slaughter_end")
    private OffsetDateTime slaughterEnd;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private BatchStatus status;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;
}
