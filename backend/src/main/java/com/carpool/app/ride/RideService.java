package com.carpool.app.ride;

import com.carpool.app.fare.FareService;
import com.carpool.app.matching.MatchingService;
import com.carpool.app.ride.dto.CreateRideRequestDto;
import com.carpool.app.ride.dto.RideRequestListDto;
import com.carpool.app.ride.dto.RideResponseDto;
import com.carpool.app.trip.*;
import com.carpool.app.user.AppUser;
import com.carpool.app.user.AppUserRepository;
import com.carpool.app.user.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RideService {

  private final RideRequestRepository rideRequestRepository;
  private final TripRepository tripRepository;
  private final TripRiderRepository tripRiderRepository;
  private final AppUserRepository appUserRepository;
  private final MatchingService matchingService;
  private final FareService fareService;

  @Transactional
  public RideResponseDto bookRide(CreateRideRequestDto dto) {
    AppUser passenger = currentUser();
    if (passenger.getRole() != Role.PASSENGER) throw new RuntimeException("Only PASSENGER can book rides");

    RideRequest incoming = RideRequest.builder()
      .passenger(passenger)
      .rideType(dto.getRideType())
      .pickupLat(dto.getPickupLat()).pickupLng(dto.getPickupLng())
      .dropLat(dto.getDropLat()).dropLng(dto.getDropLng())
      .pickupName(dto.getPickupName()).dropName(dto.getDropName())
      .status(RideStatus.OPEN)
      .createdAt(LocalDateTime.now())
      .build();
    rideRequestRepository.save(incoming);

    if (dto.getRideType() == RideType.SOLO) return createSoloTrip(incoming);
    return createCarpoolTrip(incoming);
  }

  public List<RideRequestListDto> getAvailableCarpoolRides() {
    AppUser me = currentUser();
    List<RideRequest> open = rideRequestRepository
      .findByStatusAndRideTypeAndPassengerNot(RideStatus.OPEN, RideType.CARPOOL, me);
    return open.stream().map(r -> {
      double km = haversine(r.getPickupLat(), r.getPickupLng(), r.getDropLat(), r.getDropLng());
      double fare = fareService.riderFare(km, RideType.CARPOOL, 1.0);
      return RideRequestListDto.builder()
        .id(r.getId())
        .passengerName(r.getPassenger().getFullName())
        .passengerEmail(r.getPassenger().getEmail())
        .pickupName(r.getPickupName())
        .dropName(r.getDropName())
        .pickupLat(r.getPickupLat()).pickupLng(r.getPickupLng())
        .dropLat(r.getDropLat()).dropLng(r.getDropLng())
        .status(r.getStatus().name())
        .rideType(r.getRideType().name())
        .createdAt(r.getCreatedAt())
        .estimatedKm(km)
        .estimatedFare(fare)
        .build();
    }).collect(Collectors.toList());
  }

  public List<RideRequestListDto> getMyRequests() {
    AppUser me = currentUser();
    return rideRequestRepository.findByPassengerOrderByCreatedAtDesc(me).stream().map(r -> {
      double km = haversine(r.getPickupLat(), r.getPickupLng(), r.getDropLat(), r.getDropLng());
      double fare = fareService.riderFare(km, r.getRideType(), 1.0);
      return RideRequestListDto.builder()
        .id(r.getId()).passengerName(r.getPassenger().getFullName())
        .pickupName(r.getPickupName()).dropName(r.getDropName())
        .status(r.getStatus().name()).rideType(r.getRideType().name())
        .createdAt(r.getCreatedAt()).estimatedKm(km).estimatedFare(fare)
        .build();
    }).collect(Collectors.toList());
  }

  private RideResponseDto createSoloTrip(RideRequest req) {
    double km = haversine(req.getPickupLat(), req.getPickupLng(), req.getDropLat(), req.getDropLng());
    double fare = fareService.riderFare(km, RideType.SOLO, 1.0);
    Trip trip = Trip.builder().driver(findAnyDriverOrNull()).rideType(RideType.SOLO)
      .status(TripStatus.CREATED).totalKm(km).totalFare(fare).createdAt(LocalDateTime.now()).build();
    tripRepository.save(trip);
    tripRiderRepository.save(TripRider.builder().trip(trip).passenger(req.getPassenger())
      .request(req).riderKm(km).fare(fare).build());
    req.setStatus(RideStatus.MATCHED);
    rideRequestRepository.save(req);
    return RideResponseDto.builder().requestId(req.getId()).tripId(trip.getId())
      .rideType(RideType.SOLO).status("SOLO_TRIP_CREATED")
      .estimatedRiderKm(km).estimatedFare(fare).matchedRequestIds(List.of()).build();
  }

  private RideResponseDto createCarpoolTrip(RideRequest incoming) {
    List<RideRequest> pool = rideRequestRepository.findByStatusAndRideType(RideStatus.OPEN, RideType.CARPOOL);
    List<RideRequest> matches = matchingService.compatibleForCarpool(incoming, pool);
    Trip trip = Trip.builder().driver(findAnyDriverOrNull()).rideType(RideType.CARPOOL)
      .status(TripStatus.CREATED).totalKm(0.0).totalFare(0.0).createdAt(LocalDateTime.now()).build();
    tripRepository.save(trip);
    List<RideRequest> riders = new ArrayList<>();
    riders.add(incoming); riders.addAll(matches);
    double totalFare = 0.0; double riderKmIncoming = 0.0;
    for (RideRequest r : riders) {
      double km = haversine(r.getPickupLat(), r.getPickupLng(), r.getDropLat(), r.getDropLng());
      double fare = fareService.riderFare(km, RideType.CARPOOL, 1.0);
      if (r.getId().equals(incoming.getId())) riderKmIncoming = km;
      tripRiderRepository.save(TripRider.builder().trip(trip).passenger(r.getPassenger())
        .request(r).riderKm(km).fare(fare).build());
      r.setStatus(RideStatus.MATCHED); rideRequestRepository.save(r);
      totalFare += fare;
    }
    double pooledKm = riders.stream().mapToDouble(r ->
      haversine(r.getPickupLat(), r.getPickupLng(), r.getDropLat(), r.getDropLng())).sum() * 0.75;
    trip.setTotalKm(pooledKm); trip.setTotalFare(totalFare); tripRepository.save(trip);
    return RideResponseDto.builder().requestId(incoming.getId()).tripId(trip.getId())
      .rideType(RideType.CARPOOL).status("CARPOOL_TRIP_CREATED")
      .estimatedRiderKm(riderKmIncoming)
      .estimatedFare(fareService.riderFare(riderKmIncoming, RideType.CARPOOL, 1.0))
      .matchedRequestIds(matches.stream().map(RideRequest::getId).toList()).build();
  }

  private AppUser currentUser() {
    String email = SecurityContextHolder.getContext().getAuthentication().getName();
    return appUserRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found"));
  }

  private AppUser findAnyDriverOrNull() {
    return appUserRepository.findAll().stream()
      .filter(u -> u.getRole() == Role.DRIVER).findFirst().orElse(null);
  }

  private double haversine(double lat1, double lon1, double lat2, double lon2) {
    final double R = 6371.0;
    double dLat = Math.toRadians(lat2 - lat1), dLon = Math.toRadians(lon2 - lon1);
    double a = Math.sin(dLat/2)*Math.sin(dLat/2)
      + Math.cos(Math.toRadians(lat1))*Math.cos(Math.toRadians(lat2))*Math.sin(dLon/2)*Math.sin(dLon/2);
    return 2 * R * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
  }
}
