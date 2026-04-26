package com.carpool.app.trip;

import com.carpool.app.user.AppUser;
import com.carpool.app.user.AppUserRepository;
import com.carpool.app.user.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/trips")
@RequiredArgsConstructor
public class TripController {

  private final TripRepository tripRepository;
  private final TripRiderRepository tripRiderRepository;
  private final AppUserRepository appUserRepository;

  @GetMapping("/driver")
  public List<TripResponseDto> driverTrips() {
    AppUser driver = currentUser();
    if (driver.getRole() != Role.DRIVER) throw new RuntimeException("Only drivers can access this");
    return tripRepository.findByDriverOrderByCreatedAtDesc(driver)
      .stream().map(this::toDto).collect(Collectors.toList());
  }

  @PutMapping("/{id}/status")
  public TripResponseDto updateStatus(@PathVariable Long id, @RequestParam String status) {
    AppUser user = currentUser();
    Trip trip = tripRepository.findById(id).orElseThrow(() -> new RuntimeException("Trip not found"));
    trip.setStatus(TripStatus.valueOf(status));
    tripRepository.save(trip);
    return toDto(trip);
  }

  private TripResponseDto toDto(Trip trip) {
    List<TripRider> riders = tripRiderRepository.findByTrip(trip);
    List<TripResponseDto.RiderInfo> riderInfos = riders.stream().map(r -> {
      String pickup = r.getRequest() != null ? r.getRequest().getPickupName() : null;
      String drop = r.getRequest() != null ? r.getRequest().getDropName() : null;
      return TripResponseDto.RiderInfo.builder()
        .passengerId(r.getPassenger().getId())
        .passengerName(r.getPassenger().getFullName())
        .passengerEmail(r.getPassenger().getEmail())
        .pickupName(pickup != null ? pickup : "Unknown pickup")
        .dropName(drop != null ? drop : "Unknown drop")
        .riderKm(r.getRiderKm())
        .fare(r.getFare())
        .build();
    }).collect(Collectors.toList());

    return TripResponseDto.builder()
      .tripId(trip.getId())
      .rideType(trip.getRideType().name())
      .status(trip.getStatus().name())
      .totalKm(trip.getTotalKm())
      .totalFare(trip.getTotalFare())
      .createdAt(trip.getCreatedAt())
      .riders(riderInfos)
      .build();
  }

  private AppUser currentUser() {
    String email = SecurityContextHolder.getContext().getAuthentication().getName();
    return appUserRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found"));
  }
}
