package com.carpool.app.ride.dto;

import com.carpool.app.ride.RideType;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateRideRequestDto {
  @NotNull private RideType rideType;
  @NotNull private Double pickupLat;
  @NotNull private Double pickupLng;
  @NotNull private Double dropLat;
  @NotNull private Double dropLng;
  private String pickupName;
  private String dropName;
}
