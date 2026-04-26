package com.carpool.app.ride.dto;

import com.carpool.app.ride.RideType;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class RideResponseDto {
  private Long requestId;
  private Long tripId;
  private RideType rideType;
  private String status;
  private Double estimatedRiderKm;
  private Double estimatedFare;
  private List<Long> matchedRequestIds;
}