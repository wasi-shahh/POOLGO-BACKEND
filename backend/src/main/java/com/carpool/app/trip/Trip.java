package com.carpool.app.trip;

import com.carpool.app.ride.RideType;
import com.carpool.app.user.AppUser;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "trip")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class Trip {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne
  @JoinColumn(name = "driver_id")
  private AppUser driver;

  @Enumerated(EnumType.STRING)
  @Column(name = "ride_type", nullable = false, length = 20)
  private RideType rideType;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private TripStatus status;

  @Column(name = "total_km")
  private Double totalKm;

  @Column(name = "total_fare")
  private Double totalFare;

  @Column(name = "created_at", nullable = false)
  private LocalDateTime createdAt;
}