package com.carpool.app.ride;

import com.carpool.app.ride.dto.CreateRideRequestDto;
import com.carpool.app.ride.dto.RideRequestListDto;
import com.carpool.app.ride.dto.RideResponseDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/rides")
@RequiredArgsConstructor
public class RideController {

  private final RideService rideService;

  @PostMapping("/book")
  public RideResponseDto book(@Valid @RequestBody CreateRideRequestDto dto) {
    return rideService.bookRide(dto);
  }

  @GetMapping("/available")
  public List<RideRequestListDto> availableCarpool() {
    return rideService.getAvailableCarpoolRides();
  }

  @GetMapping("/my-requests")
  public List<RideRequestListDto> myRequests() {
    return rideService.getMyRequests();
  }
}
