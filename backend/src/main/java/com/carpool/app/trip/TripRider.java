package com.carpool.app.trip;

import com.carpool.app.ride.RideRequest;
import com.carpool.app.user.AppUser;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "trip_rider")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class TripRider {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne
  @JoinColumn(name = "trip_id", nullable = false)
  private Trip trip;

  @ManyToOne
  @JoinColumn(name = "passenger_id", nullable = false)
  private AppUser passenger;

  @ManyToOne
  @JoinColumn(name = "request_id")
  private RideRequest request;

  @Column(name = "rider_km", nullable = false)
  private Double riderKm;

  @Column(nullable = false)
  private Double fare;
}