package com.carpool.app.ride;

import com.carpool.app.user.AppUser;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity @Table(name = "ride_request")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class RideRequest {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne @JoinColumn(name = "passenger_id", nullable = false)
  private AppUser passenger;

  @Enumerated(EnumType.STRING) @Column(name = "ride_type", nullable = false, length = 20)
  private RideType rideType;

  @Column(name = "pickup_lat", nullable = false) private Double pickupLat;
  @Column(name = "pickup_lng", nullable = false) private Double pickupLng;
  @Column(name = "drop_lat", nullable = false) private Double dropLat;
  @Column(name = "drop_lng", nullable = false) private Double dropLng;

  @Column(name = "pickup_name", length = 255) private String pickupName;
  @Column(name = "drop_name", length = 255) private String dropName;

  @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20)
  private RideStatus status;

  @Column(name = "created_at", nullable = false) private LocalDateTime createdAt;
}
