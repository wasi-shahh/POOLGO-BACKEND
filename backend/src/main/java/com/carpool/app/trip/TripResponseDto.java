package com.carpool.app.trip;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data @Builder
public class TripResponseDto {
  private Long tripId;
  private String rideType;
  private String status;
  private Double totalKm;
  private Double totalFare;
  private LocalDateTime createdAt;
  private List<RiderInfo> riders;

  @Data @Builder
  public static class RiderInfo {
    private Long passengerId;
    private String passengerName;
    private String passengerEmail;
    private String pickupName;
    private String dropName;
    private Double riderKm;
    private Double fare;
  }
}
