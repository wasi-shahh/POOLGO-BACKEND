package com.carpool.app.ride.dto;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data @Builder
public class RideRequestListDto {
  private Long id;
  private String passengerName;
  private String passengerEmail;
  private String pickupName;
  private String dropName;
  private Double pickupLat;
  private Double pickupLng;
  private Double dropLat;
  private Double dropLng;
  private String status;
  private String rideType;
  private LocalDateTime createdAt;
  private Double estimatedKm;
  private Double estimatedFare;
}
