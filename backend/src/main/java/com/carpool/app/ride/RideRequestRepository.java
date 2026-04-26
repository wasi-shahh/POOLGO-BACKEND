package com.carpool.app.ride;

import com.carpool.app.user.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RideRequestRepository extends JpaRepository<RideRequest, Long> {
  List<RideRequest> findByStatusAndRideType(RideStatus status, RideType rideType);
  List<RideRequest> findByPassengerOrderByCreatedAtDesc(AppUser passenger);
  List<RideRequest> findByStatusAndRideTypeAndPassengerNot(RideStatus status, RideType rideType, AppUser passenger);
}
